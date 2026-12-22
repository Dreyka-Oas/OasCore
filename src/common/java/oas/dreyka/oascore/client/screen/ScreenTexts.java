package oas.dreyka.oascore.client.screen;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.IntStream;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import oas.dreyka.oascore.api.option.FlagLine;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.client.screen.model.FlagTexts;
import oas.dreyka.oascore.client.screen.model.list.ListEdit;
import oas.dreyka.oascore.config.ModTexts;
import oas.dreyka.oascore.config.sync.payload.schema.OptionSchema;

/** The texts and colours shared by the parts of the screen. */
public final class ScreenTexts {
    public static final int GREY = 0xFFA0A0A0;
    public static final int HIGHLIGHT_FILL = 0x1AFFFFFF;
    public static final int GREY_RGB = GREY & 0xFFFFFF;
    public static final int TEXT_HALF_HEIGHT = 4;
    private static final String REFUSAL_LINE = "oascore.refusal.line";
    private static final Component NOT_SENT = Component.translatable("oascore.screen.not_sent");

    private ScreenTexts() {
    }

    public static Component optionName(String modId, OptionSchema option) {
        return Component.translatableWithFallback(nameKey(modId, option), option.name());
    }

    public static Component tooltip(String modId, OptionSchema option) {
        return Component.translatableWithFallback(ModTexts.tooltipKey(nameKey(modId, option)), option.tooltip());
    }

    private static String nameKey(String modId, OptionSchema option) {
        return option.line().map(FlagLine::nameKey).orElseGet(() -> ModTexts.optionKey(modId, option.key()));
    }

    public static Component categoryTitle(String modId, OptionSchema option) {
        return Component.translatableWithFallback(ModTexts.categoryKey(modId, option.category()), option.categoryTitle());
    }

    public static Component value(String modId, OptionSchema option, String text) {
        return switch (option.kind()) {
            case BOOL -> CommonComponents.optionStatus(Boolean.parseBoolean(text));
            case CHOICE -> {
                int index = option.choices().indexOf(text);
                yield index < 0 ? Component.literal(text) : choiceName(modId, option, index);
            }
            case INTEGER, DECIMAL, TEXT -> Component.literal(text);
            case FLAGS -> flags(modId, option, text);
            case LIST -> listSummary(ListEdit.entries(text));
        };
    }

    public static Component choiceName(String modId, OptionSchema option, int index) {
        return Component.translatableWithFallback(choiceKey(modId, option, index), option.choiceNames().get(index));
    }

    public static Component choiceTooltip(String modId, OptionSchema option, int index) {
        return Component.translatableWithFallback(ModTexts.tooltipKey(choiceKey(modId, option, index)), "");
    }

    private static String choiceKey(String modId, OptionSchema option, int index) {
        return ModTexts.optionKey(modId, option.optionKey()) + "." + option.choices().get(index);
    }

    private static Component flags(String modId, OptionSchema option, String text) {
        if (FlagTexts.isInherited(text)) {
            return Component.translatable("oascore.screen.flags.inherited");
        }
        Set<String> blocked = FlagTexts.blocked(text, option.choices());
        List<Component> names = IntStream.range(0, option.choices().size())
            .filter(index -> blocked.contains(option.choices().get(index)))
            .mapToObj(index -> choiceName(modId, option, index))
            .toList();
        return ComponentUtils.formatList(names, Component.literal(", "));
    }

    public static Optional<Component> range(OptionSchema option) {
        if (option.bounded()) {
            return Optional.of(Component.translatable("oascore.screen.range", option.min(), option.max()));
        }
        if (!option.min().isEmpty()) {
            return Optional.of(Component.translatable("oascore.screen.at_least", option.min()));
        }
        if (!option.max().isEmpty()) {
            return Optional.of(Component.translatable("oascore.screen.at_most", option.max()));
        }
        return Optional.empty();
    }

    public static Component refusal(String modName, Component optionName, Refusal refusal) {
        return Component.translatable(REFUSAL_LINE, modName, optionName, reason(refusal));
    }

    public static Component reason(Refusal refusal) {
        return Component.translatable(refusal.translationKey(), refusal.arguments().toArray());
    }

    public static Component entryReason(Refusal refusal) {
        return Component.translatable(refusal.translationKey().replace("oascore.refusal.", "oascore.entries."),
            refusal.arguments().toArray());
    }

    /** Why an entry was refused, or that it never reached the server. */
    public static Component entryMessage(Optional<Refusal> reason) {
        return reason.map(ScreenTexts::entryReason).orElse(NOT_SENT);
    }

    public static Component notSent(String modName, Component optionName) {
        return Component.translatable(REFUSAL_LINE, modName, optionName,
            NOT_SENT);
    }

    public static Component listSummary(List<String> entries) {
        return entries.isEmpty()
            ? Component.translatable("oascore.screen.list.empty").withStyle(style -> style.withColor(GREY_RGB))
            : Component.literal(ListEdit.summary(entries, Integer.MAX_VALUE, String::length));
    }
}
