package jp.amaterasu_hyouka.core.dialog;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import jp.amaterasu_hyouka.core.util.ItemUtil;
import jp.amaterasu_hyouka.core.util.TextUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.function.Consumer;

public final class RenameDialog {
    private RenameDialog(){}

    private static final String NAME_INPUT = "name";

    public static final DialogBody NAME_COLOR_FORMAT_HELP = DialogBody.plainMessage(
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

    public record RenameDialogBody(DialogBody content, DialogBody preview) {
        public static RenameDialogBody init(){return new RenameDialogBody(NAME_COLOR_FORMAT_HELP, null);}
        public RenameDialogBody withPreview(DialogBody preview){return new RenameDialogBody(content, preview);}
        public List<DialogBody> toBody() {
            return preview == null ? List.of(content) : List.of(content, preview);
        }
    }

    public static void show(Player player, ItemStack item, Consumer<String> onSave){show(player, ItemUtil.getItemCustomName(item), onSave);}
    public static void show(Player player, Component currentName, Consumer<String> onSave){show(player, currentName == null ? "" : LegacyComponentSerializer.legacyAmpersand().serialize(currentName), onSave);}
    public static void show(Player player, String currentName, Consumer<String> onSave) {
        String initialInput = TextUtil.toAmpersandColorCodes(currentName);
        show(player, initialInput, onSave, RenameDialogBody.init());
    }

    public static void show(Player player, String initialInput, Consumer<String> onSave, RenameDialogBody body) {
        DialogInput nameInput = DialogInput.text(NAME_INPUT, Component.text("新しい名前")).initial(initialInput).build();

        ActionButton preview = ActionButton.builder(Component.text("プレビュー"))
                .action(DialogAction.customClick((response, audience) -> {
                    if(audience != player || !player.isOnline())return;

                    String input = response.getText(NAME_INPUT);
                    if(input == null)return;

                    Component name = LegacyComponentSerializer.legacySection().deserialize(TextUtil.formatName(input));
                    DialogBody previewBody = DialogBody.plainMessage(Component.text("プレビュー").append(Component.newline()).append(name));
                    show(player, input, onSave, body.withPreview(previewBody));
                }, ClickCallback.Options.builder().build()))
                .build();
        ActionButton save = ActionButton.builder(Component.text("保存"))
                .action(DialogAction.customClick((response, audience) -> {
                    if(audience != player || !player.isOnline())return;

                    String input = response.getText(NAME_INPUT);
                    if(input == null)return;

                    player.closeDialog();
                    onSave.accept(TextUtil.formatName(input));
                }, ClickCallback.Options.builder().build()))
                .build();
        ActionButton cancel = ActionButton.builder(Component.text("キャンセル")).build();

        Dialog dialog = Dialog.create(builder -> builder.empty()
                .base(DialogBase.builder(Component.text("名前を変更"))
                        .pause(false)
                        .afterAction(DialogBase.DialogAfterAction.NONE)
                        .body(body.toBody())
                        .inputs(List.of(nameInput))
                        .build())
                .type(DialogType.multiAction(List.of(preview, save), cancel, 2)));

        player.showDialog(dialog);
    }
}
