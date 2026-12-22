package oas.dreyka.oascore.client.screen.row;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.client.screen.model.Remembered;
import oas.dreyka.oascore.client.screen.widget.ShortText;
import oas.dreyka.oascore.config.sync.payload.schema.OptionSchema;

/** The name and the tooltip of an option. */
final class RowText {
    private static final int TOOLTIP_WIDTH = 220;

    private final String modId;
    private final String name;
    private final Font font;
    private final Remembered<Integer, ShortText> shortName;
    private final Remembered<OptionSchema, List<FormattedCharSequence>> tooltip;

    RowText(String modId, OptionSchema option, Font font) {
        this.modId = modId;
        this.font = font;
        this.name = ScreenTexts.optionName(modId, option).getString();
        this.shortName = new Remembered<>(width -> ShortText.of(font, name, width));
        this.tooltip = new Remembered<>(this::lines);
    }

    ShortText name(int width) {
        return shortName.get(width);
    }

    List<FormattedCharSequence> tooltip(OptionSchema option) {
        return tooltip.get(option);
    }

    private List<FormattedCharSequence> lines(OptionSchema option) {
        List<Component> parts = new ArrayList<>();
        parts.add(ScreenTexts.optionName(modId, option).copy().withStyle(ChatFormatting.YELLOW));
        Component description = ScreenTexts.tooltip(modId, option);
        if (!description.getString().isEmpty()) {
            parts.add(description);
        }
        Component defaultValue = ScreenTexts.value(modId, option, option.defaultText());
        parts.add(Component.translatable("oascore.screen.default", defaultValue).withStyle(ChatFormatting.GRAY));
        ScreenTexts.range(option).ifPresent(range -> parts.add(range.copy().withStyle(ChatFormatting.GRAY)));
        if (option.display()) {
            parts.add(Component.translatable("oascore.screen.local").withStyle(ChatFormatting.DARK_AQUA));
        }
        List<FormattedCharSequence> lines = new ArrayList<>();
        parts.forEach(part -> lines.addAll(font.split(part, TOOLTIP_WIDTH)));
        return lines;
    }
}
