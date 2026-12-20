package cloud.crimsonrift.core.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.command.CommandSender;

import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Text {
    private static final Pattern DURATION_PATTERN = Pattern.compile("(\\d+)(mo|[smhdw])", Pattern.CASE_INSENSITIVE);
    private static final LegacyComponentSerializer SERIALIZER = LegacyComponentSerializer.builder()
            .character('&').hexColors().useUnusualXRepeatedCharacterHexFormat().build();

    private Text() {}

    public static Component color(String msg) {
        return (msg == null || msg.isEmpty()) ? Component.empty() : SERIALIZER.deserialize(msg);
    }

    public static void send(CommandSender sender, String prefix, String msg) {
        sender.sendMessage(color(prefix + msg));
    }

    public static void sendRaw(CommandSender sender, String msg) {
        sender.sendMessage(color(msg));
    }

    /** Parses durations like 30s, 10m, 2h, 7d, 1w, 1mo into milliseconds. Returns -1 if invalid. */
    public static long parseDurationMillis(String input) {
        if (input == null || input.isEmpty()) return -1;
        Matcher m = DURATION_PATTERN.matcher(input);
        long total = 0;
        boolean found = false;
        while (m.find()) {
            found = true;
            long val = Long.parseLong(m.group(1));
            total += switch (m.group(2).toLowerCase()) {
                case "s" -> TimeUnit.SECONDS.toMillis(val);
                case "m" -> TimeUnit.MINUTES.toMillis(val);
                case "h" -> TimeUnit.HOURS.toMillis(val);
                case "d" -> TimeUnit.DAYS.toMillis(val);
                case "w" -> TimeUnit.DAYS.toMillis(val * 7);
                case "mo" -> TimeUnit.DAYS.toMillis(val * 30);
                default -> 0;
            };
        }
        return found ? total : -1;
    }

    public static String formatDuration(long millis) {
        if (millis <= 0) return "0s";
        long sec = millis / 1000L;
        long d = sec / 86400; sec %= 86400;
        long h = sec / 3600; sec %= 3600;
        long m = sec / 60; sec %= 60;
        StringBuilder sb = new StringBuilder();
        if (d > 0) sb.append(d).append("d ");
        if (h > 0) sb.append(h).append("h ");
        if (m > 0) sb.append(m).append("m ");
        if (sec > 0 || sb.isEmpty()) sb.append(sec).append("s");
        return sb.toString().trim();
    }
}
