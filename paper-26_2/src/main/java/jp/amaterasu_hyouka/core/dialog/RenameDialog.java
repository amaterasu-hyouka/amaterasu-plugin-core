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
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.function.Consumer;

import static jp.amaterasu_hyouka.core.dialog.ColorHelpBody.COLOR_HELP_BODY;

public final class RenameDialog {
    private RenameDialog(){}

    private static final String NAME_INPUT = "name";

    public record RenameDialogBody(DialogBody content, DialogBody preview) {
        public static RenameDialogBody init(){return new RenameDialogBody(COLOR_HELP_BODY, null);}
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
