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

public class RankListener implements Listener {
    private final CrimsonCore plugin;
    public RankListener(CrimsonCore plugin) { this.plugin = plugin; }
    @EventHandler(priority = EventPriority.LOW) public void onJoin(PlayerJoinEvent e) { plugin.ranks().apply(e.getPlayer()); }
    @EventHandler public void onQuit(PlayerQuitEvent e) { plugin.ranks().detach(e.getPlayer()); }
    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true) public void onChat(AsyncChatEvent e) {
        if (!plugin.getConfig().getBoolean("ranks.format-chat", true)) return;
        Player p = e.getPlayer();
        String out = plugin.getConfig().getString("ranks.chat-format", "%prefix%&f%player% &#A0A0B0» &f%message%")
                .replace("%prefix%", plugin.ranks().getPlayerPrefix(p.getUniqueId()))
                .replace("%player%", p.getName())
                .replace("%message%", PlainTextComponentSerializer.plainText().serialize(e.message()));
        e.renderer((src, name, msg, viewer) -> Text.color(out));
    }
}
