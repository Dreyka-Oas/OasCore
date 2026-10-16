package oas.dreyka.oascore.client.screen.row;

import java.util.function.Supplier;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.config.sync.payload.OptionSchema;

final class ResetButton {
    private static final int ICON = 13;
    private static final Identifier SPRITE = Identifier.fromNamespaceAndPath("oascore", "widget/reset");

    private final Button button;

    ResetButton(String modId, OptionSchema option, Supplier<OptionSchema> current, Runnable press) {
        Component back = Component.translatable("oascore.screen.reset", ScreenTexts.value(modId, option, option.defaultText()));
        this.button = SpriteIconButton.builder(back, pressed -> press.run(), true)
            .sprite(SPRITE, ICON, ICON)
            .size(OptionRow.CONTROL_HEIGHT, OptionRow.CONTROL_HEIGHT)
            .withTootip()
            .narration(message -> AbstractWidget.wrapDefaultNarrationMessage(
                CommonComponents.optionNameValue(ScreenTexts.optionName(modId, current.get()), back)))
            .build();
    }

    Button widget() {
        return button;
    }

    void update(OptionRow row, OptionSchema option) {
        button.visible = !option.currentText().equals(option.defaultText());
        if (!button.visible && row.getFocused() == button) {
            row.setFocused(row.controls().getFirst());
        }
    }
}
