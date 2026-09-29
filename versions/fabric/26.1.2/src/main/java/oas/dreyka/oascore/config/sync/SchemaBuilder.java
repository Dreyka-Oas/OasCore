package oas.dreyka.oascore.config.sync;

import java.util.List;
import java.util.Map;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.api.option.BoolOption;
import oas.dreyka.oascore.api.option.ChoiceOption;
import oas.dreyka.oascore.api.option.DoubleOption;
import oas.dreyka.oascore.api.option.IntOption;
import oas.dreyka.oascore.api.option.Option;
import oas.dreyka.oascore.api.option.TextOption;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.ModTexts;
import oas.dreyka.oascore.config.Setting;
import oas.dreyka.oascore.config.sync.payload.ModSchema;
import oas.dreyka.oascore.config.sync.payload.OptionSchema;

public final class SchemaBuilder {
    private SchemaBuilder() {
    }

    public static ModSchema build(ModSettings settings, Side side, ModTexts texts, String languageCode) {
        String modId = settings.modId();
        Map<String, String> lang = texts.lang(modId, languageCode);
        List<OptionSchema> options = settings.settings(side).stream()
            .map(setting -> option(modId, setting, lang))
            .toList();
        return new ModSchema(modId, texts.name(modId), options);
    }

    private static OptionSchema option(String modId, Setting<?> setting, Map<String, String> lang) {
        Option<?> option = setting.option();
        String key = option.key();
        String prefix = modId + ".config." + key;
        List<String> choices = option instanceof ChoiceOption<?> choice ? choice.names() : List.of();
        List<String> choiceNames = choices.stream().map(name -> lang.getOrDefault(prefix + "." + name, name)).toList();
        return new OptionSchema(key, setting.category(),
            lang.getOrDefault(modId + ".category." + setting.category(), setting.category()),
            setting.side() == Side.DISPLAY, kind(option), lang.getOrDefault(prefix, key),
            lang.getOrDefault(prefix + ".tooltip", ""), option.defaultText(), setting.currentText(),
            option.range().map(Option.Range::min).orElse(""), option.range().map(Option.Range::max).orElse(""),
            option instanceof TextOption text ? text.maxLength() : 0, choices, choiceNames);
    }

    private static OptionSchema.Kind kind(Option<?> option) {
        return switch (option) {
            case BoolOption _ -> OptionSchema.Kind.BOOL;
            case IntOption _ -> OptionSchema.Kind.INTEGER;
            case DoubleOption _ -> OptionSchema.Kind.DECIMAL;
            case TextOption _ -> OptionSchema.Kind.TEXT;
            case ChoiceOption<?> _ -> OptionSchema.Kind.CHOICE;
        };
    }
}
