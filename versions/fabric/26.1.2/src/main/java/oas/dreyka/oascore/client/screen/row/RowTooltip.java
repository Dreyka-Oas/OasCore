package oas.dreyka.oascore.client.screen.row;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.config.sync.payload.OptionSchema;

public final class RowTooltip {
    private static final int WIDTH = 220;

    private RowTooltip() {
    }

    public static List<FormattedCharSequence> lines(Font font, String modId, OptionSchema option) {
        List<Component> parts = new ArrayList<>();
        parts.add(ScreenTexts.optionName(modId, option).copy().withStyle(ChatFormatting.YELLOW));
        Component tooltip = ScreenTexts.tooltip(modId, option);
        if (!tooltip.getString().isEmpty()) {
            parts.add(tooltip);
        }
        Component defaultValue = ScreenTexts.value(modId, option, option.defaultText());
        parts.add(Component.translatable("oascore.screen.default", defaultValue).withStyle(ChatFormatting.GRAY));
        if (option.bounded()) {
            parts.add(Component.translatable("oascore.screen.range", option.min(), option.max())
                .withStyle(ChatFormatting.GRAY));
        }
        if (option.display()) {
            parts.add(Component.translatable("oascore.screen.local").withStyle(ChatFormatting.DARK_AQUA));
        }
        List<FormattedCharSequence> lines = new ArrayList<>();
        parts.forEach(part -> lines.addAll(font.split(part, WIDTH)));
        return lines;
    }
}
