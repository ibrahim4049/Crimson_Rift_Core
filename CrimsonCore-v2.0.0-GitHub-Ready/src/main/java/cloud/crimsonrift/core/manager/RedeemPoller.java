package cloud.crimsonrift.core.manager;

import cloud.crimsonrift.core.CrimsonCore;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitTask;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RedeemPoller {
    private static final Pattern CMD_PATTERN = Pattern.compile("\"command\"\\s*:\\s*\"([^\"]+)\"");
    private final CrimsonCore plugin;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private BukkitTask task;

    public RedeemPoller(CrimsonCore plugin) { this.plugin = plugin; }

    public void start() {
        stop();
        if (!plugin.getConfig().getBoolean("redeem-poller.enabled", false)) return;
        String url = plugin.getConfig().getString("redeem-poller.endpoint-url", "");
        String secret = plugin.getConfig().getString("redeem-poller.secret-token", "");
        if (url.isEmpty() || secret.equals("CHANGE_ME_SECRET")) {
            plugin.getLogger().warning("Redeem poller enabled, but endpoint-url or secret-token is not configured!");
            return;
        }
        long ticks = Math.max(10, plugin.getConfig().getLong("redeem-poller.poll-interval-seconds", 30)) * 20L;
        task = Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, () -> poll(url, secret), ticks, ticks);
        plugin.getLogger().info("Redeem Queue Poller started (" + url + ").");
    }

    public void stop() { if (task != null) { task.cancel(); task = null; } }

    private void poll(String url, String secret) {
        try {
            HttpRequest req = HttpRequest.newBuilder().uri(URI.create(url)).timeout(Duration.ofSeconds(8))
                    .header("Authorization", "Bearer " + secret).GET().build();
            HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() != 200) return;
            Matcher m = CMD_PATTERN.matcher(res.body());
            while (m.find()) {
                String cmd = m.group(1);
                Bukkit.getScheduler().runTask(plugin, () -> {
                    plugin.getLogger().info("[RedeemPoller] Executing: " + cmd);
                    Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd);
                });
            }
        } catch (Exception e) { plugin.getLogger().fine("RedeemPoller error: " + e.getMessage()); }
    }
}
