package cloud.crimsonrift.core.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.command.CommandSender;

public final class Text {
    private static final LegacyComponentSerializer SERIALIZER = LegacyComponentSerializer.builder()
            .character('&').hexColors().useUnusualXRepeatedCharacterHexFormat().build();
    private Text() {}
    public static Component color(String msg) { return (msg == null || msg.isEmpty()) ? Component.empty() : SERIALIZER.deserialize(msg); }
    public static void send(CommandSender sender, String prefix, String msg) { sender.sendMessage(color(prefix + msg)); }
}
