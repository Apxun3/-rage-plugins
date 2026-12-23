package ru.rage.core.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.ChatColor;

public final class MiniMessageUtil {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();

    private MiniMessageUtil() {
    }

    public static Component parse(String text) {
        return MINI_MESSAGE.deserialize(text);
    }

    public static String serialize(Component component) {
        return MINI_MESSAGE.serialize(component);
    }

    public static Component parseGradient(String gradientStart, String gradientEnd, String text) {
        return MINI_MESSAGE.deserialize(
                "<gradient:" + gradientStart + ":" + gradientEnd + ">" + text + "</gradient>"
        );
    }

    public static String stripHex(String text) {
        return ChatColor.stripColor(text);
    }
}
