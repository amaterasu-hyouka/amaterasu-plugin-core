package jp.amaterasu_hyouka.core.dialog;

import io.papermc.paper.registry.data.dialog.body.DialogBody;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

final class ColorHelpBody {
    private ColorHelpBody() {}

    static final DialogBody COLOR_HELP_BODY = DialogBody.plainMessage(
            Component.text("色や装飾のコードを入力できます。")
                    .append(Component.newline())
                    .append(Component.newline())
                    .append(row(color("&0", "黒", NamedTextColor.BLACK),
                            color("&1", "濃い青", NamedTextColor.DARK_BLUE),
                            color("&2", "濃い緑", NamedTextColor.DARK_GREEN),
                            color("&3", "濃い水色", NamedTextColor.DARK_AQUA)))
                    .append(Component.newline())
                    .append(row(color("&4", "濃い赤", NamedTextColor.DARK_RED),
                            color("&5", "濃い紫", NamedTextColor.DARK_PURPLE),
                            color("&6", "金色", NamedTextColor.GOLD),
                            color("&7", "灰色", NamedTextColor.GRAY)))
                    .append(Component.newline())
                    .append(row(color("&8", "濃い灰色", NamedTextColor.DARK_GRAY),
                            color("&9", "青", NamedTextColor.BLUE),
                            color("&a", "緑", NamedTextColor.GREEN),
                            color("&b", "水色", NamedTextColor.AQUA)))
                    .append(Component.newline())
                    .append(row(color("&c", "赤", NamedTextColor.RED),
                            color("&d", "ピンク", NamedTextColor.LIGHT_PURPLE),
                            color("&e", "黄色", NamedTextColor.YELLOW),
                            color("&f", "白", NamedTextColor.WHITE)))
                    .append(Component.newline())
                    .append(Component.newline())
                    .append(row(decoration("&l", "太字", TextDecoration.BOLD),
                            decoration("&n", "下線", TextDecoration.UNDERLINED),
                            decoration("&o", "斜体", TextDecoration.ITALIC),
                            decoration("&m", "取り消し線", TextDecoration.STRIKETHROUGH)))
                    .append(Component.newline())
                    .append(row(Component.text("&r リセット"),
                            decoration("&k ランダム表示", "a", TextDecoration.OBFUSCATED))),
            280);

    private static Component row(Component... entries) {
        return Component.join(JoinConfiguration.separator(Component.text("  ")), entries);
    }
    private static Component color(String code, String label, NamedTextColor color) {
        String paddedLabel = label + "　".repeat(4 - label.length());
        return Component.text("■", color).append(Component.space()).append(Component.text(code + " " + paddedLabel, NamedTextColor.WHITE));
    }
    private static Component decoration(String code, String sample, TextDecoration decoration) {
        return Component.text(code).append(Component.space()).append(Component.text(sample).decorate(decoration));
    }
}
