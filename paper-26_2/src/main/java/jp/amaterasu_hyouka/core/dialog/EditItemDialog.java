package jp.amaterasu_hyouka.core.dialog;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.input.TextDialogInput;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import jp.amaterasu_hyouka.core.util.ItemUtil;
import jp.amaterasu_hyouka.core.util.TextUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

public final class EditItemDialog {
    private EditItemDialog(){}

    private static final String NAME_INPUT = "name";
    private static final String LORE_INPUT = "lore";

    public static void show(Player player, ItemStack item, BiConsumer<String, String> onSave) {
        ItemStack original = ItemUtil.getItemOrDefault(item);
        Component name = ItemUtil.getItemCustomName(item);
        List<Component> lore = ItemUtil.hasNoMeta(original) ? null : original.getItemMeta().lore();
        String initialName = name == null ? "" : LegacyComponentSerializer.legacyAmpersand().serialize(name);
        String initialLore = lore == null ? "" : lore.stream()
                .map(LegacyComponentSerializer.legacyAmpersand()::serialize)
                .collect(Collectors.joining("\n"));
        show(player, original.getType(), initialName, initialLore, onSave, null);
    }

    private static void show(Player player, Material material, String initialName, String initialLore, BiConsumer<String, String> onSave, DialogBody addBody) {
        DialogInput nameInput = DialogInput.text(NAME_INPUT, Component.text("名前"))
                .initial(initialName)
                .width(240)
                .build();
        DialogInput loreInput = DialogInput.text(LORE_INPUT, Component.text("説明")).initial(initialLore)
                .width(240)
                .maxLength(Math.max(8192, initialLore.length()))
                .multiline(TextDialogInput.MultilineOptions.create(null, 72))
                .build();
        ActionButton preview = ActionButton.builder(Component.text("プレビュー"))
                .action(DialogAction.customClick((response, audience) -> {
                    if(audience != player || !player.isOnline())return;

                    String name = response.getText(NAME_INPUT);
                    String lore = response.getText(LORE_INPUT);
                    if(name == null || lore == null)return;

                    ItemStack item = previewItem(material, name, lore);
                    Component customName = ItemUtil.getItemCustomName(item);
                    Component previewLabel = customName == null
                            ? Component.translatable(item.getType().translationKey()) : customName;
                    DialogBody previewBody = DialogBody.item(item)
                            .description(DialogBody.plainMessage(previewLabel, 80))
                            .showTooltip(true)
                            .build();
                    show(player, material, name, lore, onSave, previewBody);
                }, ClickCallback.Options.builder().build()))
                .build();
        ActionButton save = ActionButton.builder(Component.text("保存"))
                .action(DialogAction.customClick((response, audience) -> {
                    if (audience != player || !player.isOnline()) return;

                    String name = response.getText(NAME_INPUT);
                    String lore = response.getText(LORE_INPUT);
                    if(name == null || lore == null)return;

                    player.closeDialog();
                    onSave.accept(name, lore);
                }, ClickCallback.Options.builder().build()))
                .build();
        ActionButton cancel = ActionButton.builder(Component.text("キャンセル")).build();

        List<DialogBody> body = new ArrayList<>(2);
        body.add(ColorHelpBody.COLOR_HELP_BODY);
        if (addBody != null) body.add(addBody);
        Dialog dialog = Dialog.create(builder -> builder.empty()
                .base(DialogBase.builder(Component.text("アイテムを編集"))
                        .pause(false)
                        .afterAction(DialogBase.DialogAfterAction.NONE)
                        .body(body)
                        .inputs(List.of(nameInput, loreInput))
                        .build())
                .type(DialogType.multiAction(List.of(preview, save), cancel, 2)));
        player.showDialog(dialog);
    }

    private static ItemStack previewItem(Material material, String name, String lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if(meta == null)return item;

        if (!name.isBlank()) {
            Component previewName = LegacyComponentSerializer.legacySection().deserialize(TextUtil.formatName(name));
            meta.customName(previewName.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE));
        }
        if (!lore.isEmpty()) {
            List<? extends Component> previewLore = Arrays.stream(lore.split("\\R", -1))
                    .map(line -> ChatColor.translateAlternateColorCodes('&', line))
                    .map(LegacyComponentSerializer.legacySection()::deserialize)
                    .map(line -> line.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE))
                    .toList();
            meta.lore(previewLore);
        }
        item.setItemMeta(meta);
        return item;
    }
}
