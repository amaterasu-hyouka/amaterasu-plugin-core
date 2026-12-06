package jp.amaterasu_hyouka.core.dialog;

import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;
import org.bukkit.entity.Player;

public final class CancelButton {
    private CancelButton() {}

    public static ActionButton create() {
        return ActionButton.builder(Component.text("キャンセル"))
                .action(DialogAction.customClick((response, audience) -> {
                    if (audience instanceof Player player && player.isOnline()) player.closeDialog();
                }, ClickCallback.Options.builder().build()))
                .build();
    }
}
