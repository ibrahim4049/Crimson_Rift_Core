package cloud.crimsonrift.core.command;

import cloud.crimsonrift.core.CrimsonCore;
import cloud.crimsonrift.core.db.DatabaseManager;
import cloud.crimsonrift.core.util.Text;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

public class CoreCommand implements CommandExecutor {
    private static final SimpleDateFormat DATE_FMT = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    private final CrimsonCore plugin;
    public CoreCommand(CrimsonCore plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        switch (command.getName().toLowerCase()) {
            case "core" -> {
                if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
                    plugin.reloadConfig();
                    plugin.ranks().load();
                    plugin.ranks().startExpiryTask();
                    plugin.automation().startAll();
                    plugin.redeemPoller().start();
                    Text.send(sender, plugin.prefix(), "&#38D399CrimsonCore v2.0.0 reloaded!");
                } else {
                    Text.send(sender, plugin.prefix(), "&#FFB800CrimsonCore v2.0.0 (SQLite) &#A0A0B0| Tracked Players: &#38D399"
                            + plugin.db().getTotalTrackedPlayers() + " &#A0A0B0| ClearLag in &#FF6B35"
                            + plugin.automation().getClearLagCountdown() + "s");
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
        if (args.length < 1) {
            Text.send(sender, plugin.prefix(), "&#FF6B35Usage: /rank <set|settemp|create|del|addperm|delperm|list|info|history>");
            return;
        }
        switch (args[0].toLowerCase()) {
            case "list" -> Text.send(sender, plugin.prefix(), "&#A0A0B0Ranks: &#FFB800" + String.join(", ", plugin.ranks().getRanks()));
            case "set" -> {
                if (args.length < 3) { Text.send(sender, plugin.prefix(), "&#FF6B35Usage: /rank set <player> <rank>"); return; }
                if (!plugin.ranks().rankExists(args[2])) { Text.send(sender, plugin.prefix(), "&#FF1E42Rank not found."); return; }
                OfflinePlayer t = Bukkit.getOfflinePlayer(args[1]);
                plugin.ranks().setPermanentRank(t.getUniqueId(), args[1], args[2], sender.getName());
                Text.send(sender, plugin.prefix(), "&#38D399Set &#FFB800" + args[1] + "&#38D399's permanent rank to &#FFB800" + args[2] + "&#38D399.");
            }
            case "settemp" -> {
                if (args.length < 4) { Text.send(sender, plugin.prefix(), "&#FF6B35Usage: /rank settemp <player> <rank> <duration> &7(e.g. 7d, 30d, 1mo)"); return; }
                if (!plugin.ranks().rankExists(args[2])) { Text.send(sender, plugin.prefix(), "&#FF1E42Rank not found."); return; }
                long dur = Text.parseDurationMillis(args[3]);
                if (dur <= 0) { Text.send(sender, plugin.prefix(), "&#FF1E42Invalid duration! Use e.g. 30m, 2h, 7d, 1w, 1mo."); return; }
                OfflinePlayer t = Bukkit.getOfflinePlayer(args[1]);
                plugin.ranks().setTempRank(t.getUniqueId(), args[1], args[2], dur, sender.getName());
                Text.send(sender, plugin.prefix(), "&#38D399Gave &#FFB800" + args[1] + " &#38D399temp rank &#FFB800" + args[2]
                        + " &#38D399for &#FF6B35" + Text.formatDuration(dur) + "&#38D399.");
                if (t.getPlayer() != null) {
                    Text.send(t.getPlayer(), plugin.prefix(), "&#38D399You received temporary rank &#FFB800" + args[2]
                            + " &#38D399for &#FF6B35" + Text.formatDuration(dur) + "&#38D399!");
                }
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
                OfflinePlayer t = Bukkit.getOfflinePlayer(args[1]);
                DatabaseManager.RankRecord rec = plugin.db().getRankRecord(t.getUniqueId());
                String rank = plugin.ranks().getPlayerRank(t.getUniqueId());
                Text.sendRaw(sender, "&#FF1E42&l✦ ʀᴀɴᴋ ɪɴꜰᴏ: &#FFB800" + args[1]);
                Text.sendRaw(sender, "&#A0A0B0- Rank: &#38D399" + rank + " " + plugin.ranks().getPrefix(rank));
                if (rec != null && rec.isTemp()) {
                    long rem = rec.expiresAt() - System.currentTimeMillis();
                    Text.sendRaw(sender, "&#A0A0B0- Type: &#FF6B35Temporary &7(expires in &#FFB800" + Text.formatDuration(rem) + "&7)");
                    Text.sendRaw(sender, "&#A0A0B0- Fallback: &f" + (rec.previousRank() != null ? rec.previousRank() : "default"));
                } else {
                    Text.sendRaw(sender, "&#A0A0B0- Type: &#38D399Permanent");
                }
            }
            case "history" -> {
                if (args.length < 2) return;
                OfflinePlayer t = Bukkit.getOfflinePlayer(args[1]);
                List<DatabaseManager.AuditEntry> entries = plugin.db().getRecentHistory(t.getUniqueId(), 8);
                Text.sendRaw(sender, "&#FF1E42&l✦ ʀᴀɴᴋ ʜɪꜱᴛᴏʀʏ: &#FFB800" + args[1]);
                if (entries.isEmpty()) {
                    Text.sendRaw(sender, "&#A0A0B0No rank changes recorded in SQLite yet.");
                } else {
                    for (DatabaseManager.AuditEntry e : entries) {
                        Text.sendRaw(sender, "&#A0A0B0[" + DATE_FMT.format(new Date(e.createdAt())) + "] &#FFB800" + e.action()
                                + " &f" + e.rankId() + " &#A0A0B0(" + e.duration() + ") by &#38D399" + e.actor());
                    }
                }
            }
        }
    }
}
