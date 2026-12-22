package oas.dreyka.oascore.client.screen.row;

import java.util.function.Supplier;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.client.view.ButtonPress;
import oas.dreyka.oascore.client.view.IconButton;
import oas.dreyka.oascore.config.sync.payload.schema.OptionSchema;

/** Puts an option back to its default. Hidden while the option already has it. */
final class ResetButton {
    private static final int ICON = 13;
    private static final String SPRITE = "oascore:widget/reset";

    private final IconButton button;

    ResetButton(String modId, OptionSchema option, Supplier<OptionSchema> current, Runnable press) {
        Component back = Component.translatable("oascore.screen.reset", ScreenTexts.value(modId, option, option.defaultText()));
        this.button = new IconButton(OptionRow.CONTROL_HEIGHT, new IconButton.Icon(SPRITE, ICON), back, new ButtonPress(press,
            () -> CommonComponents.optionNameValue(ScreenTexts.optionName(modId, current.get()), back)));
    }

    IconButton widget() {
        return button;
    }

    void update(OptionRow row, OptionSchema option) {
        button.setShown(!option.currentText().equals(option.defaultText()));
        if (!button.isShown() && row.hasFocus(button)) {
            row.focus(row.controls().get(0));
        }
    }
}
