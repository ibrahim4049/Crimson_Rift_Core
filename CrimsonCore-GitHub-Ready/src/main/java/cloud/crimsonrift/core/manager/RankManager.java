package cloud.crimsonrift.core.manager;

import cloud.crimsonrift.core.CrimsonCore;
import cloud.crimsonrift.core.util.Text;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.permissions.PermissionAttachment;
import java.io.File;
import java.io.IOException;
import java.util.*;

public class RankManager {
    private final CrimsonCore plugin;
    private File ranksFile, playersFile;
    private FileConfiguration ranksCfg, playersCfg;
    private final Map<UUID, PermissionAttachment> attachments = new HashMap<>();

    public RankManager(CrimsonCore plugin) { this.plugin = plugin; load(); }

    public void load() {
        ranksFile = new File(plugin.getDataFolder(), "ranks.yml");
        if (!ranksFile.exists()) plugin.saveResource("ranks.yml", false);
        ranksCfg = YamlConfiguration.loadConfiguration(ranksFile);
        playersFile = new File(plugin.getDataFolder(), "players.yml");
        if (!playersFile.exists()) { playersFile.getParentFile().mkdirs(); try { playersFile.createNewFile(); } catch (IOException ignored) {} }
        playersCfg = YamlConfiguration.loadConfiguration(playersFile);
        for (Player p : Bukkit.getOnlinePlayers()) apply(p);
    }

    public void saveAsync(FileConfiguration cfg, File file) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> { try { cfg.save(file); } catch (IOException e) { plugin.getLogger().warning("Failed saving " + file.getName()); } });
    }
    public void saveSync() {
        try { ranksCfg.save(ranksFile); } catch (IOException ignored) {}
        try { playersCfg.save(playersFile); } catch (IOException ignored) {}
    }

    public Set<String> getRanks() { ConfigurationSection s = ranksCfg.getConfigurationSection("groups"); return s == null ? Collections.emptySet() : s.getKeys(false); }
    public boolean rankExists(String rank) { return ranksCfg.contains("groups." + rank.toLowerCase(Locale.ROOT)); }

    public void createRank(String rank, String prefix) {
        String k = "groups." + rank.toLowerCase(Locale.ROOT);
        ranksCfg.set(k + ".prefix", prefix);
        ranksCfg.set(k + ".weight", 1);
        ranksCfg.set(k + ".inheritance", Collections.emptyList());
        ranksCfg.set(k + ".permissions", Collections.emptyList());
        saveAsync(ranksCfg, ranksFile);
    }
    public boolean deleteRank(String rank) {
        String k = "groups." + rank.toLowerCase(Locale.ROOT);
        if (!ranksCfg.contains(k)) return false;
        ranksCfg.set(k, null); saveAsync(ranksCfg, ranksFile); return true;
    }
    public void addPermission(String rank, String perm) {
        String path = "groups." + rank.toLowerCase(Locale.ROOT) + ".permissions";
        List<String> perms = new ArrayList<>(ranksCfg.getStringList(path));
        if (!perms.contains(perm)) perms.add(perm);
        ranksCfg.set(path, perms); saveAsync(ranksCfg, ranksFile); refreshOnline();
    }
    public void removePermission(String rank, String perm) {
        String path = "groups." + rank.toLowerCase(Locale.ROOT) + ".permissions";
        List<String> perms = new ArrayList<>(ranksCfg.getStringList(path));
        perms.remove(perm); ranksCfg.set(path, perms); saveAsync(ranksCfg, ranksFile); refreshOnline();
    }

    public String getPlayerRank(UUID uuid) { return playersCfg.getString(uuid + ".rank", plugin.getConfig().getString("ranks.default-rank", "member")); }
    public void setPlayerRank(UUID uuid, String rank) {
        playersCfg.set(uuid + ".rank", rank.toLowerCase(Locale.ROOT));
        saveAsync(playersCfg, playersFile);
        Player p = Bukkit.getPlayer(uuid); if (p != null) apply(p);
    }
    public String getPrefix(String rank) { return ranksCfg.getString("groups." + rank.toLowerCase(Locale.ROOT) + ".prefix", ""); }
    public String getPlayerPrefix(UUID uuid) { return getPrefix(getPlayerRank(uuid)); }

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
        for (String perm : perms) { if (perm.startsWith("-")) att.setPermission(perm.substring(1), false); else att.setPermission(perm, true); }
        attachments.put(p.getUniqueId(), att);
        if (plugin.getConfig().getBoolean("ranks.update-tab-name", true)) p.playerListName(Text.color(getPrefix(rank) + "&f" + p.getName()));
        p.recalculatePermissions();
    }
    public void detach(Player p) { PermissionAttachment old = attachments.remove(p.getUniqueId()); if (old != null) p.removeAttachment(old); }
    public void refreshOnline() { for (Player p : Bukkit.getOnlinePlayers()) apply(p); }
}
