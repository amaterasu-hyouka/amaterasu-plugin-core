package jp.amaterasu_hyouka.core.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.ChatColor;

public class TextUtil {
    private TextUtil(){}

    public static Component clearItalic(Component component) {
        return component.decoration(TextDecoration.ITALIC, false);
    }

    public static String formatName(String input) {
        return ChatColor.translateAlternateColorCodes('&', input.trim());
    }

    public static String toAmpersandColorCodes(String text) {
        return text == null ? "" : text.replace(ChatColor.COLOR_CHAR, '&');
    }
}
