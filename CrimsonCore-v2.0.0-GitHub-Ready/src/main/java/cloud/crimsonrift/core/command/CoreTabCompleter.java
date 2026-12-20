package cloud.crimsonrift.core.command;

import cloud.crimsonrift.core.CrimsonCore;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.*;

public class CoreTabCompleter implements TabCompleter {
    private final CrimsonCore plugin;
    public CoreTabCompleter(CrimsonCore plugin) { this.plugin = plugin; }

    private List<String> match(String prefix, Iterable<String> opts) {
        String low = prefix.toLowerCase();
        List<String> out = new ArrayList<>();
        for (String s : opts) if (s.toLowerCase().startsWith(low)) out.add(s);
        return out;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        String name = cmd.getName().toLowerCase();
        if (name.equals("core") && args.length == 1) return match(args[0], List.of("reload", "info"));
        if (name.equals("clearlag") && args.length == 1) return match(args[0], List.of("run"));
        if (name.equals("rank")) {
            if (args.length == 1) return match(args[0], List.of("set", "settemp", "create", "del", "addperm", "delperm", "list", "info", "history"));
            if (args.length == 2) {
                return switch (args[0].toLowerCase()) {
                    case "set", "settemp", "info", "history" -> match(args[1], Bukkit.getOnlinePlayers().stream().map(Player::getName).toList());
                    default -> match(args[1], plugin.ranks().getRanks());
                };
            }
            if (args.length == 3 && (args[0].equalsIgnoreCase("set") || args[0].equalsIgnoreCase("settemp"))) {
                return match(args[2], plugin.ranks().getRanks());
            }
            if (args.length == 4 && args[0].equalsIgnoreCase("settemp")) {
                return match(args[3], List.of("1h", "1d", "7d", "14d", "30d", "1mo"));
            }
        }
        return Collections.emptyList();
    }
}
