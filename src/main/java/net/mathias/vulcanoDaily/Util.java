package net.mathias.vulcanoDaily;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.ChatColor;

public final class Util {

    private Util() {}

    private static final LegacyComponentSerializer LEGACY =
            LegacyComponentSerializer.legacyAmpersand();

    public static Component c(String s) {
        if (s == null) return Component.empty();
        return LEGACY.deserialize(s);
    }

    public static String color(String s) {
        if (s == null) return "";
        return ChatColor.translateAlternateColorCodes('&', s);
    }

    public static String formatDuration(long millis) {
        long totalSeconds = millis / 1000;
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;

        if (hours <= 0 && minutes <= 0) return "wenigen Minuten";
        if (hours <= 0) return minutes + " Minuten";
        if (minutes == 0) return hours + " Stunden";
        return hours + " Std " + minutes + " Min";
    }
}
