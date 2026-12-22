package cloud.crimsonrift.core.listener;

import cloud.crimsonrift.core.CrimsonCore;
import cloud.crimsonrift.core.util.Text;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.lang.reflect.Method;
import java.util.UUID;

public class RankListener implements Listener {
    private final CrimsonCore plugin;

    public RankListener(CrimsonCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onJoin(PlayerJoinEvent e) {
        plugin.ranks().apply(e.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        plugin.ranks().detach(e.getPlayer());
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onChat(AsyncChatEvent e) {
        if (!plugin.getConfig().getBoolean("ranks.format-chat", true)) return;
        Player p = e.getPlayer();
        String prefix = getLivePrefix(p.getUniqueId());
        String msgText = PlainTextComponentSerializer.plainText().serialize(e.message());

        String out = plugin.getConfig().getString("ranks.chat-format", "%prefix%&f%player% &#A0A0B0» &f%message%")
                .replace("%prefix%", prefix)
                .replace("%player%", p.getName())
                .replace("%message%", msgText);

        e.renderer((src, name, msg, viewer) -> Text.color(out));
    }

    private String getLivePrefix(UUID uuid) {
        try {
            Class<?> providerClass = Class.forName("net.luckperms.api.LuckPermsProvider");
            Object lp = providerClass.getMethod("get").invoke(null);
            Object userManager = lp.getClass().getMethod("getUserManager").invoke(lp);
            Method getUser = userManager.getClass().getMethod("getUser", UUID.class);
            Object user = getUser.invoke(userManager, uuid);
            if (user != null) {
                Object cachedData = user.getClass().getMethod("getCachedData").invoke(user);
                Object metaData = cachedData.getClass().getMethod("getMetaData").invoke(cachedData);
                Object lpPrefix = metaData.getClass().getMethod("getPrefix").invoke(metaData);
                if (lpPrefix instanceof String s && !s.isBlank()) {
                    return s.endsWith(" ") ? s : s + " ";
                }
            }
        } catch (Throwable ignored) {
            // LuckPerms not installed or not ready; fallback below
        }
        return plugin.ranks().getPlayerPrefix(uuid);
    }
}
