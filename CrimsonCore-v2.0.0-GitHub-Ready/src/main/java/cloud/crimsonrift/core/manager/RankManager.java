package cloud.crimsonrift.core.manager;

import cloud.crimsonrift.core.CrimsonCore;
import cloud.crimsonrift.core.db.DatabaseManager;
import cloud.crimsonrift.core.util.Text;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.permissions.PermissionAttachment;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class RankManager {
    private final CrimsonCore plugin;
    private File ranksFile;
    private FileConfiguration ranksCfg;
    private final Map<UUID, PermissionAttachment> attachments = new HashMap<>();
    private BukkitTask expiryTask;

    public RankManager(CrimsonCore plugin) {
        this.plugin = plugin;
        load();
        startExpiryTask();
    }

    public void load() {
        ranksFile = new File(plugin.getDataFolder(), "ranks.yml");
        if (!ranksFile.exists()) plugin.saveResource("ranks.yml", false);
        ranksCfg = YamlConfiguration.loadConfiguration(ranksFile);
        for (Player p : Bukkit.getOnlinePlayers()) apply(p);
    }

    public void startExpiryTask() {
        stopExpiryTask();
        long ticks = Math.max(10, plugin.getConfig().getLong("ranks.expiry-check-seconds", 30)) * 20L;
        expiryTask = Bukkit.getScheduler().runTaskTimer(plugin, this::processExpiredRanks, ticks, ticks);
    }

    public void stopExpiryTask() {
        if (expiryTask != null) { expiryTask.cancel(); expiryTask = null; }
    }

    private void processExpiredRanks() {
        long now = System.currentTimeMillis();
        List<DatabaseManager.RankRecord> expired = plugin.db().getExpiredTempRanks(now);
        String defaultRank = plugin.getConfig().getString("ranks.default-rank", "default");
        for (DatabaseManager.RankRecord rec : expired) {
            String fallback = (rec.previousRank() != null && rankExists(rec.previousRank())) ? rec.previousRank() : defaultRank;
            plugin.db().setRank(rec.uuid(), rec.name(), fallback, null, -1L);
            plugin.db().logAudit(rec.uuid(), rec.name(), "EXPIRED", rec.rankId() + " -> " + fallback, "SYSTEM", "expired");
            Player online = Bukkit.getPlayer(rec.uuid());
            if (online != null) {
                apply(online);
                Text.send(online, plugin.prefix(), "&#FF6B35Your temporary rank &#FFB800" + rec.rankId()
                        + " &#FF6B35has expired. Returned to &#A0A0B0" + fallback + "&#FF6B35.");
            }
            plugin.getLogger().info("[TempRank] Expired " + rec.rankId() + " for " + rec.name() + " -> restored " + fallback);
        }
    }

    public void saveRanksAsync() {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try { ranksCfg.save(ranksFile); } catch (IOException e) { plugin.getLogger().warning("Failed saving ranks.yml"); }
        });
    }

    public Set<String> getRanks() {
        ConfigurationSection s = ranksCfg.getConfigurationSection("groups");
        return s == null ? Collections.emptySet() : s.getKeys(false);
    }

    public boolean rankExists(String rank) {
        return ranksCfg.contains("groups." + rank.toLowerCase(Locale.ROOT));
    }

    public void createRank(String rank, String prefix) {
        String k = "groups." + rank.toLowerCase(Locale.ROOT);
        ranksCfg.set(k + ".prefix", prefix);
        ranksCfg.set(k + ".weight", 1);
        ranksCfg.set(k + ".inheritance", Collections.emptyList());
        ranksCfg.set(k + ".permissions", Collections.emptyList());
        saveRanksAsync();
    }

    public boolean deleteRank(String rank) {
        String k = "groups." + rank.toLowerCase(Locale.ROOT);
        if (!ranksCfg.contains(k)) return false;
        ranksCfg.set(k, null);
        saveRanksAsync();
        return true;
    }

    public void addPermission(String rank, String perm) {
        String path = "groups." + rank.toLowerCase(Locale.ROOT) + ".permissions";
        List<String> perms = new ArrayList<>(ranksCfg.getStringList(path));
        if (!perms.contains(perm)) perms.add(perm);
        ranksCfg.set(path, perms);
        saveRanksAsync();
        refreshOnline();
    }

    public void removePermission(String rank, String perm) {
        String path = "groups." + rank.toLowerCase(Locale.ROOT) + ".permissions";
        List<String> perms = new ArrayList<>(ranksCfg.getStringList(path));
        perms.remove(perm);
        ranksCfg.set(path, perms);
        saveRanksAsync();
        refreshOnline();
    }

    public String getPlayerRank(UUID uuid) {
        String def = plugin.getConfig().getString("ranks.default-rank", "default");
        DatabaseManager.RankRecord rec = plugin.db().getRankRecord(uuid);
        if (rec == null) return def;
        if (rec.isExpired(System.currentTimeMillis())) {
            String fallback = (rec.previousRank() != null && rankExists(rec.previousRank())) ? rec.previousRank() : def;
            plugin.db().setRank(uuid, rec.name(), fallback, null, -1L);
            return fallback;
        }
        return rec.rankId();
    }

    public void setPermanentRank(UUID uuid, String name, String rank, String actor) {
        String clean = rank.toLowerCase(Locale.ROOT);
        plugin.db().setRank(uuid, name, clean, null, -1L);
        plugin.db().logAudit(uuid, name, "SET_PERM", clean, actor, "permanent");
        Player p = Bukkit.getPlayer(uuid);
        if (p != null) apply(p);
    }

    public void setTempRank(UUID uuid, String name, String rank, long durationMs, String actor) {
        String clean = rank.toLowerCase(Locale.ROOT);
        String currentRank = getPlayerRank(uuid);
        DatabaseManager.RankRecord existing = plugin.db().getRankRecord(uuid);
        // Preserve underlying permanent rank if extending/replacing a temp rank
        String fallback = (existing != null && existing.isTemp() && existing.previousRank() != null)
                ? existing.previousRank() : currentRank;
        if (fallback.equalsIgnoreCase(clean)) fallback = plugin.getConfig().getString("ranks.default-rank", "default");

        long expiresAt = System.currentTimeMillis() + durationMs;
        plugin.db().setRank(uuid, name, clean, fallback, expiresAt);
        plugin.db().logAudit(uuid, name, "SET_TEMP", clean, actor, Text.formatDuration(durationMs));
        Player p = Bukkit.getPlayer(uuid);
        if (p != null) apply(p);
    }

    public String getPrefix(String rank) {
        return ranksCfg.getString("groups." + rank.toLowerCase(Locale.ROOT) + ".prefix", "");
    }

    public String getPlayerPrefix(UUID uuid) {
        return getPrefix(getPlayerRank(uuid));
    }

    private void collectPermissions(String rank, Set<String> out, Set<String> visited) {
        String key = rank.toLowerCase(Locale.ROOT);
        if (!visited.add(key)) return;
        for (String parent : ranksCfg.getStringList("groups." + key + ".inheritance")) collectPermissions(parent, out, visited);
        out.addAll(ranksCfg.getStringList("groups." + key + ".permissions"));
    }

    public void apply(Player p) {
        detach(p);
        String rank = getPlayerRank(p.getUniqueId());
        PermissionAttachment att = p.addAttachment(plugin);
        Set<String> perms = new LinkedHashSet<>();
        collectPermissions(rank, perms, new HashSet<>());
        for (String perm : perms) {
            if (perm.startsWith("-")) att.setPermission(perm.substring(1), false);
            else att.setPermission(perm, true);
        }
        attachments.put(p.getUniqueId(), att);
        if (plugin.getConfig().getBoolean("ranks.update-tab-name", true)) {
            p.playerListName(Text.color(getPrefix(rank) + "&f" + p.getName()));
        }
        p.recalculatePermissions();
    }

    public void detach(Player p) {
        PermissionAttachment old = attachments.remove(p.getUniqueId());
        if (old != null) p.removeAttachment(old);
    }

    public void refreshOnline() {
        for (Player p : Bukkit.getOnlinePlayers()) apply(p);
    }
}
