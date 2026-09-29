package oas.dreyka.oascore.client.screen;

import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.config.sync.payload.OptionSchema;

public final class ScreenTexts {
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
        };
    }

    public static Component choiceName(String modId, OptionSchema option, int index) {
        String key = modId + ".config." + option.key() + "." + option.choices().get(index);
        return Component.translatableWithFallback(key, option.choiceNames().get(index));
    }

    public static Component refusal(String modName, Component optionName, Refusal refusal) {
        Component reason = Component.translatable(refusal.translationKey(), refusal.arguments().toArray());
        return Component.translatable("oascore.refusal.line", modName, optionName, reason);
    }

    public static Component notSent(String modName, Component optionName) {
        return Component.translatable("oascore.refusal.line", modName, optionName,
            Component.translatable("oascore.screen.not_sent"));
    }
}
