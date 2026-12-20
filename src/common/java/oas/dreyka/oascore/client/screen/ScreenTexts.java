package oas.dreyka.oascore.client.screen;

import java.util.List;
import java.util.Optional;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.client.screen.model.ListEdit;
import oas.dreyka.oascore.config.sync.payload.OptionSchema;

public final class ScreenTexts {
    public static final int GREY = 0xFFA0A0A0;
    public static final int HIGHLIGHT_FILL = 0x1AFFFFFF;

    private ScreenTexts() {
    }

    public static Component optionName(String modId, OptionSchema option) {
        return Component.translatableWithFallback(modId + ".config." + option.key(), option.name());
    }

    public static Component tooltip(String modId, OptionSchema option) {
        return Component.translatableWithFallback(modId + ".config." + option.key() + ".tooltip", option.tooltip());
    }

    public static Component categoryTitle(String modId, OptionSchema option) {
        return Component.translatableWithFallback(modId + ".category." + option.category(), option.categoryTitle());
    }

    public static Component value(String modId, OptionSchema option, String text) {
        return switch (option.kind()) {
            case BOOL -> CommonComponents.optionStatus(Boolean.parseBoolean(text));
            case CHOICE -> {
                int index = option.choices().indexOf(text);
                yield index < 0 ? Component.literal(text) : choiceName(modId, option, index);
            }
            case INTEGER, DECIMAL, TEXT -> Component.literal(text);
            case LIST -> listSummary(ListEdit.entries(text));
        };
    }

    public static Component choiceName(String modId, OptionSchema option, int index) {
        String key = modId + ".config." + option.key() + "." + option.choices().get(index);
        return Component.translatableWithFallback(key, option.choiceNames().get(index));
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
        return Component.translatable("oascore.refusal.line", modName, optionName, reason(refusal));
    }

    public static Component reason(Refusal refusal) {
        return Component.translatable(refusal.translationKey(), refusal.arguments().toArray());
    }

    public static Component entryReason(Refusal refusal) {
        return Component.translatable(refusal.translationKey().replace("oascore.refusal.", "oascore.entries."),
            refusal.arguments().toArray());
    }

    public static Component notSent(String modName, Component optionName) {
        return Component.translatable("oascore.refusal.line", modName, optionName,
            Component.translatable("oascore.screen.not_sent"));
    }

    public static Component listSummary(List<String> entries) {
        return entries.isEmpty()
            ? Component.translatable("oascore.screen.list.empty").withStyle(style -> style.withColor(GREY & 0xFFFFFF))
            : Component.literal(ListEdit.summary(entries, Integer.MAX_VALUE, String::length));
    }
}
