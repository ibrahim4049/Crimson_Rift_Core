package cloud.crimsonrift.core.command;

import cloud.crimsonrift.core.CrimsonCore;
import cloud.crimsonrift.core.util.Text;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import java.util.Arrays;

public class CoreCommand implements CommandExecutor {
    private final CrimsonCore plugin;
    public CoreCommand(CrimsonCore plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        switch (command.getName().toLowerCase()) {
            case "core" -> {
                if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
                    plugin.reloadConfig(); plugin.ranks().load(); plugin.automation().startAll(); plugin.redeemPoller().start();
                    Text.send(sender, plugin.prefix(), "&#38D399CrimsonCore reloaded!");
                } else {
                    Text.send(sender, plugin.prefix(), "&#FFB800CrimsonCore v1.0.0 &#A0A0B0| ClearLag in &#FF6B35"
                            + plugin.automation().getClearLagCountdown() + "s &#A0A0B0| Ranks: &#38D399" + plugin.ranks().getRanks().size());
                }
            }
            case "selector" -> {
                if (!(sender instanceof Player p)) { Text.send(sender, plugin.prefix(), "&cPlayers only."); return true; }
                plugin.lobby().openSelector(p);
            }
            case "clearlag" -> {
                if (args.length > 0 && args[0].equalsIgnoreCase("run")) {
                    int removed = plugin.automation().runClearLag();
                    Bukkit.broadcast(Text.color(plugin.prefix() + "&#38D399Cleared &#FFB800" + removed + " &#38D399ground entities!"));
                } else {
                    Text.send(sender, plugin.prefix(), "&#A0A0B0Next ClearLag in &#FFB800" + plugin.automation().getClearLagCountdown() + "s&#A0A0B0. Use &#FF6B35/clearlag run");
                }
            }
            case "announce" -> {
                if (args.length < 1) { Text.send(sender, plugin.prefix(), "&#FF6B35Usage: /announce <message>"); return true; }
                Bukkit.broadcast(Text.color("&#FF1E42&l✦ ᴀɴɴᴏᴜɴᴄᴇᴍᴇɴᴛ &#A0A0B0» &f" + String.join(" ", args)));
            }
            case "rank" -> handleRank(sender, args);
        }
        return true;
    }

    private void handleRank(CommandSender sender, String[] args) {
        if (args.length < 1) { Text.send(sender, plugin.prefix(), "&#FF6B35Usage: /rank <set|create|del|addperm|delperm|list|info>"); return; }
        switch (args[0].toLowerCase()) {
            case "list" -> Text.send(sender, plugin.prefix(), "&#A0A0B0Ranks: &#FFB800" + String.join(", ", plugin.ranks().getRanks()));
            case "set" -> {
                if (args.length < 3) { Text.send(sender, plugin.prefix(), "&#FF6B35Usage: /rank set <player> <rank>"); return; }
                if (!plugin.ranks().rankExists(args[2])) { Text.send(sender, plugin.prefix(), "&#FF1E42Rank not found."); return; }
                OfflinePlayer t = Bukkit.getOfflinePlayer(args[1]);
                plugin.ranks().setPlayerRank(t.getUniqueId(), args[2]);
                Text.send(sender, plugin.prefix(), "&#38D399Set &#FFB800" + args[1] + "&#38D399's rank to &#FFB800" + args[2] + "&#38D399.");
            }
            case "create" -> {
                if (args.length < 3) { Text.send(sender, plugin.prefix(), "&#FF6B35Usage: /rank create <name> <prefix...>"); return; }
                String prefix = String.join(" ", Arrays.copyOfRange(args, 2, args.length)) + " ";
                plugin.ranks().createRank(args[1], prefix);
                Text.send(sender, plugin.prefix(), "&#38D399Created rank &#FFB800" + args[1] + "&#38D399.");
            }
            case "del" -> {
                if (args.length < 2) return;
                Text.send(sender, plugin.prefix(), plugin.ranks().deleteRank(args[1]) ? "&#38D399Deleted rank." : "&#FF1E42Rank not found.");
            }
            case "addperm" -> {
                if (args.length < 3) return;
                plugin.ranks().addPermission(args[1], args[2]);
                Text.send(sender, plugin.prefix(), "&#38D399Added permission &#FFB800" + args[2] + " &#38D399to &#FFB800" + args[1] + "&#38D399.");
            }
            case "delperm" -> {
                if (args.length < 3) return;
                plugin.ranks().removePermission(args[1], args[2]);
                Text.send(sender, plugin.prefix(), "&#38D399Removed permission &#FFB800" + args[2] + " &#38D399from &#FFB800" + args[1] + "&#38D399.");
            }
            case "info" -> {
                if (args.length < 2) return;
                String rank = plugin.ranks().getPlayerRank(Bukkit.getOfflinePlayer(args[1]).getUniqueId());
                Text.send(sender, plugin.prefix(), "&#FFB800" + args[1] + " &#A0A0B0rank: &#38D399" + rank);
            }
        }
    }
}
