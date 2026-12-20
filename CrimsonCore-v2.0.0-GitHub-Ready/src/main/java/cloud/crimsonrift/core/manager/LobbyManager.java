package cloud.crimsonrift.core.manager;

import cloud.crimsonrift.core.CrimsonCore;
import cloud.crimsonrift.core.util.Text;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;

public class LobbyManager {
    private final CrimsonCore plugin;
    public final NamespacedKey selectorItemKey;
    public final NamespacedKey guiCommandKey;

    public LobbyManager(CrimsonCore plugin) {
        this.plugin = plugin;
        this.selectorItemKey = new NamespacedKey(plugin, "selector_compass");
        this.guiCommandKey = new NamespacedKey(plugin, "gui_command");
    }

    public boolean isLobbyWorld(String worldName) {
        for (String w : plugin.getConfig().getStringList("lobby.worlds")) if (w.equalsIgnoreCase(worldName)) return true;
        return false;
    }

    public void giveSelectorCompass(Player p) {
        if (!plugin.getConfig().getBoolean("lobby.give-selector-compass", true)) return;
        int slot = plugin.getConfig().getInt("lobby.compass-slot", 4);
        String name = plugin.getConfig().getString("lobby.compass-name", "&#FF1E42&l✦ ꜱᴇʀᴠᴇʀ ꜱᴇʟᴇᴄᴛᴏʀ");
        ItemStack compass = new ItemStack(Material.COMPASS);
        ItemMeta meta = compass.getItemMeta();
        if (meta != null) {
            meta.displayName(Text.color(name));
            meta.getPersistentDataContainer().set(selectorItemKey, PersistentDataType.BYTE, (byte) 1);
            compass.setItemMeta(meta);
        }
        p.getInventory().setItem(slot, compass);
    }

    public boolean isSelectorCompass(ItemStack item) {
        return item != null && item.getType() == Material.COMPASS && item.hasItemMeta()
                && item.getItemMeta().getPersistentDataContainer().has(selectorItemKey, PersistentDataType.BYTE);
    }

    public void openSelector(Player p) {
        String title = plugin.getConfig().getString("selector.title", "&#FF1E42&l✦ ꜱᴇʟᴇᴄᴛ ɢᴀᴍᴇᴍᴏᴅᴇ ✦");
        int size = plugin.getConfig().getInt("selector.size", 27);
        Inventory inv = Bukkit.createInventory(null, size, Text.color(title));
        ItemStack filler = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemMeta fMeta = filler.getItemMeta();
        if (fMeta != null) { fMeta.displayName(Component.empty()); filler.setItemMeta(fMeta); }
        for (int i = 0; i < size; i++) inv.setItem(i, filler);

        ConfigurationSection items = plugin.getConfig().getConfigurationSection("selector.items");
        if (items != null) {
            for (String key : items.getKeys(false)) {
                ConfigurationSection sec = items.getConfigurationSection(key);
                if (sec == null) continue;
                int slot = sec.getInt("slot", 0);
                if (slot < 0 || slot >= size) continue;
                Material mat = Material.matchMaterial(sec.getString("material", "PAPER"));
                if (mat == null) mat = Material.PAPER;
                ItemStack icon = new ItemStack(mat);
                ItemMeta meta = icon.getItemMeta();
                if (meta != null) {
                    meta.displayName(Text.color(sec.getString("name", key)));
                    List<Component> lore = new ArrayList<>();
                    for (String line : sec.getStringList("lore")) lore.add(Text.color(line));
                    meta.lore(lore);
                    String cmd = sec.getString("command", "");
                    if (!cmd.isEmpty()) meta.getPersistentDataContainer().set(guiCommandKey, PersistentDataType.STRING, cmd);
                    icon.setItemMeta(meta);
                }
                inv.setItem(slot, icon);
            }
        }
        p.openInventory(inv);
    }
}
