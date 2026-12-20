package cloud.crimsonrift.core.listener;

import cloud.crimsonrift.core.CrimsonCore;
import cloud.crimsonrift.core.util.Text;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.*;
import org.bukkit.event.server.ServerListPingEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

public class LobbyListener implements Listener {
    private final CrimsonCore plugin;
    public LobbyListener(CrimsonCore plugin) { this.plugin = plugin; }

    private boolean isProtectedLobby(Player p) {
        return plugin.lobby().isLobbyWorld(p.getWorld().getName()) && !p.hasPermission("crimsoncore.lobby.bypass");
    }

    @EventHandler public void onPing(ServerListPingEvent event) {
        if (!plugin.getConfig().getBoolean("motd.enabled", true)) return;
        event.motd(Text.color(plugin.getConfig().getString("motd.line1", "") + "\n" + plugin.getConfig().getString("motd.line2", "")));
    }

    @EventHandler(priority = EventPriority.HIGH) public void onJoin(PlayerJoinEvent event) {
        Player p = event.getPlayer();
        if (plugin.getConfig().getBoolean("join-quit.enabled", true)) {
            String key = p.hasPlayedBefore() ? "join-quit.join-message" : "join-quit.first-join-message";
            String raw = plugin.getConfig().getString(key, "").replace("%player%", p.getName());
            event.joinMessage(raw.isEmpty() ? null : Text.color(raw));
        }
        if (plugin.lobby().isLobbyWorld(p.getWorld().getName())) plugin.lobby().giveSelectorCompass(p);
        plugin.automation().showBossBar(p);
    }

    @EventHandler public void onQuit(PlayerQuitEvent event) {
        if (plugin.getConfig().getBoolean("join-quit.enabled", true)) {
            String raw = plugin.getConfig().getString("join-quit.quit-message", "").replace("%player%", event.getPlayer().getName());
            event.quitMessage(raw.isEmpty() ? null : Text.color(raw));
        }
    }

    @EventHandler public void onWorldChange(PlayerChangedWorldEvent event) {
        if (plugin.lobby().isLobbyWorld(event.getPlayer().getWorld().getName())) plugin.lobby().giveSelectorCompass(event.getPlayer());
    }

    @EventHandler public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (plugin.lobby().isSelectorCompass(event.getItem())) { event.setCancelled(true); plugin.lobby().openSelector(event.getPlayer()); }
    }

    @EventHandler public void onGuiClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player p)) return;
        Component title = event.getView().title();
        if (title.equals(Text.color(plugin.getConfig().getString("selector.title", "&#FF1E42&l✦ ꜱᴇʟᴇᴄᴛ ɢᴀᴍᴇᴍᴏᴅᴇ ✦")))) {
            event.setCancelled(true);
            ItemStack clicked = event.getCurrentItem();
            if (clicked == null || !clicked.hasItemMeta()) return;
            String cmd = clicked.getItemMeta().getPersistentDataContainer().get(plugin.lobby().guiCommandKey, PersistentDataType.STRING);
            if (cmd != null && !cmd.isEmpty()) { p.closeInventory(); Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd.replace("%player%", p.getName())); }
            return;
        }
        if (plugin.lobby().isSelectorCompass(event.getCurrentItem()) && !p.hasPermission("crimsoncore.lobby.bypass")) event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true) public void onBreak(BlockBreakEvent e) { if (plugin.getConfig().getBoolean("lobby.protect-break-place", true) && isProtectedLobby(e.getPlayer())) e.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void onPlace(BlockPlaceEvent e) { if (plugin.getConfig().getBoolean("lobby.protect-break-place", true) && isProtectedLobby(e.getPlayer())) e.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void onDamage(EntityDamageEvent e) { if (e.getEntity() instanceof Player p && plugin.getConfig().getBoolean("lobby.protect-damage", true) && isProtectedLobby(p)) e.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void onPvp(EntityDamageByEntityEvent e) { if (e.getEntity() instanceof Player p && e.getDamager() instanceof Player && plugin.getConfig().getBoolean("lobby.protect-pvp", true) && plugin.lobby().isLobbyWorld(p.getWorld().getName())) e.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void onHunger(FoodLevelChangeEvent e) { if (e.getEntity() instanceof Player p && plugin.getConfig().getBoolean("lobby.protect-hunger", true) && plugin.lobby().isLobbyWorld(p.getWorld().getName())) e.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void onDrop(PlayerDropItemEvent e) { if (plugin.getConfig().getBoolean("lobby.protect-drop-pickup", true) && isProtectedLobby(e.getPlayer())) e.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void onPickup(EntityPickupItemEvent e) { if (e.getEntity() instanceof Player p && plugin.getConfig().getBoolean("lobby.protect-drop-pickup", true) && isProtectedLobby(p)) e.setCancelled(true); }
}
