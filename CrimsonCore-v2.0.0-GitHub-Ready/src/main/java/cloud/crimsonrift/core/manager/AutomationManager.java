package cloud.crimsonrift.core.manager;

import cloud.crimsonrift.core.CrimsonCore;
import cloud.crimsonrift.core.util.Text;
import net.kyori.adventure.bossbar.BossBar;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.*;
import org.bukkit.scheduler.BukkitTask;

import java.util.List;

public class AutomationManager {
    private final CrimsonCore plugin;
    private BukkitTask clearLagTask, announceTask, bossBarTask;
    private BossBar bossBar;
    private int countdown, announceIndex = 0, bossBarIndex = 0;

    public AutomationManager(CrimsonCore plugin) { this.plugin = plugin; }

    public void startAll() { stopAll(); startClearLag(); startAnnouncements(); startBossBar(); }
    public void stopAll() {
        if (clearLagTask != null) clearLagTask.cancel();
        if (announceTask != null) announceTask.cancel();
        if (bossBarTask != null) bossBarTask.cancel();
        if (bossBar != null) { for (Player p : Bukkit.getOnlinePlayers()) p.hideBossBar(bossBar); bossBar = null; }
    }

    private void startClearLag() {
        if (!plugin.getConfig().getBoolean("clearlag.enabled", true)) return;
        int interval = Math.max(30, plugin.getConfig().getInt("clearlag.interval-seconds", 300));
        countdown = interval;
        List<Integer> warns = plugin.getConfig().getIntegerList("clearlag.warn-at-seconds");
        clearLagTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            countdown--;
            if (warns.contains(countdown)) Bukkit.broadcast(Text.color(plugin.prefix() + "&#FF6B35Clearing dropped items & mobs in &#FFB800" + countdown + "s&#FF6B35!"));
            if (countdown <= 0) {
                int removed = runClearLag();
                Bukkit.broadcast(Text.color(plugin.prefix() + "&#38D399Cleared &#FFB800" + removed + " &#38D399ground entities!"));
                countdown = interval;
            }
        }, 20L, 20L);
    }

    public int runClearLag() {
        boolean removeItems = plugin.getConfig().getBoolean("clearlag.remove-items", true);
        boolean removeHostile = plugin.getConfig().getBoolean("clearlag.remove-hostile-mobs", true);
        boolean keepNamed = plugin.getConfig().getBoolean("clearlag.keep-named-mobs", true);
        int count = 0;
        for (World w : Bukkit.getWorlds()) {
            for (Entity e : w.getEntities()) {
                if (removeItems && e instanceof Item) { e.remove(); count++; }
                else if (removeHostile && e instanceof Monster) { if (keepNamed && e.customName() != null) continue; e.remove(); count++; }
            }
        }
        return count;
    }

    public int getClearLagCountdown() { return countdown; }

    private void startAnnouncements() {
        if (!plugin.getConfig().getBoolean("announcements.enabled", true)) return;
        List<String> msgs = plugin.getConfig().getStringList("announcements.messages");
        if (msgs.isEmpty()) return;
        long ticks = Math.max(15, plugin.getConfig().getLong("announcements.interval-seconds", 180)) * 20L;
        announceTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (Bukkit.getOnlinePlayers().isEmpty()) return;
            Bukkit.broadcast(Text.color(msgs.get(announceIndex % msgs.size())));
            announceIndex++;
        }, ticks, ticks);
    }

    private void startBossBar() {
        if (!plugin.getConfig().getBoolean("bossbar.enabled", true)) return;
        List<String> msgs = plugin.getConfig().getStringList("bossbar.messages");
        if (msgs.isEmpty()) return;
        bossBar = BossBar.bossBar(Text.color(msgs.get(0)), 1.0f, BossBar.Color.RED, BossBar.Overlay.PROGRESS);
        for (Player p : Bukkit.getOnlinePlayers()) p.showBossBar(bossBar);
        long ticks = Math.max(5, plugin.getConfig().getLong("bossbar.interval-seconds", 12)) * 20L;
        bossBarTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (bossBar == null) return;
            bossBarIndex = (bossBarIndex + 1) % msgs.size();
            bossBar.name(Text.color(msgs.get(bossBarIndex)));
        }, ticks, ticks);
    }

    public void showBossBar(Player p) { if (bossBar != null) p.showBossBar(bossBar); }
}
