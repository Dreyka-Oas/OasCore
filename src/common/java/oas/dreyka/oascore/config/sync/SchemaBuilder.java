package oas.dreyka.oascore.config.sync;

import io.netty.buffer.Unpooled;
import io.netty.handler.codec.EncoderException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.Consumer;
import net.minecraft.network.FriendlyByteBuf;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.api.option.BoolOption;
import oas.dreyka.oascore.api.option.ChoiceOption;
import oas.dreyka.oascore.api.option.DoubleOption;
import oas.dreyka.oascore.api.option.IntOption;
import oas.dreyka.oascore.api.option.ListOption;
import oas.dreyka.oascore.api.option.Option;
import oas.dreyka.oascore.api.option.TextOption;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.ModTexts;
import oas.dreyka.oascore.config.Setting;
import oas.dreyka.oascore.config.sync.payload.ModSchema;
import oas.dreyka.oascore.config.sync.payload.OptionSchema;

public final class SchemaBuilder {
    static final int MAX_TEXT = 500;
    static final int SCHEMA_BUDGET = 1_000_000;

    private SchemaBuilder() {
    }

    public static ModSchema build(ModSettings settings, Side side, ModTexts texts, String languageCode) {
        return build(settings, List.of(side), texts, languageCode);
    }

    public static ModSchema build(ModSettings settings, List<Side> sides, ModTexts texts, String languageCode) {
        String modId = settings.modId();
        Map<String, String> lang = texts.lang(modId, languageCode);
        List<OptionSchema> options = sides.stream()
            .flatMap(side -> settings.settings(side).stream())
            .map(setting -> option(modId, setting, lang))
            .toList();
        return new ModSchema(modId, texts.name(modId), options);
    }

    public static List<ModSchema> fit(List<ModSchema> mods, Consumer<ModSchema> leftOut) {
        List<ModSchema> kept = new ArrayList<>();
        int used = 0;
        for (ModSchema mod : mods.stream().map(SchemaBuilder::cutTexts).toList()) {
            OptionalInt size = wireSize(mod);
            if (size.isEmpty() || used + size.getAsInt() > SCHEMA_BUDGET) {
                leftOut.accept(mod);
            } else {
                kept.add(mod);
                used += size.getAsInt();
            }
        }
        return kept;
    }

    private static OptionalInt wireSize(ModSchema mod) {
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            ModSchema.CODEC.encode(buffer, mod);
            return OptionalInt.of(buffer.readableBytes());
        } catch (EncoderException e) {
            return OptionalInt.empty();
        } finally {
            buffer.release();
        }
    }

    static String cut(String text, int limit) {
        return text.codePointCount(0, text.length()) > limit
            ? text.substring(0, text.offsetByCodePoints(0, limit))
            : text;
    }

    private static String cut(String text) {
        return cut(text, MAX_TEXT);
    }

    private static ModSchema cutTexts(ModSchema mod) {
        return new ModSchema(mod.modId(), cut(mod.name()), mod.options().stream()
            .map(option -> new OptionSchema(option.key(), option.category(), cut(option.categoryTitle()),
                option.display(), option.kind(), cut(option.name()), cut(option.tooltip()), option.defaultText(),
                option.currentText(), option.min(), option.max(), option.maxLength(), option.choices(),
                option.choiceNames().stream().map(SchemaBuilder::cut).toList(), option.listFlavour(), option.idKind(),
                option.maxEntries()))
            .toList());
    }

    private static OptionSchema option(String modId, Setting<?> setting, Map<String, String> lang) {
        Option<?> option = setting.option();
        String key = option.key();
        String prefix = modId + ".config." + key;
        Optional<ListOption<?>> list = option instanceof ListOption<?> listOption ? Optional.<ListOption<?>>of(listOption) : Optional.empty();
        Optional<Option.Range> range = list.map(ListOption::entryRange)
            .filter(entries -> !entries.min().isEmpty())
            .or(option::range);
        List<String> choices = option instanceof ChoiceOption<?> choice ? choice.names() : List.of();
        List<String> choiceNames = choices.stream()
            .map(name -> lang.getOrDefault(prefix + "." + name, name))
            .toList();
        return new OptionSchema(key, setting.category(),
            lang.getOrDefault(modId + ".category." + setting.category(), setting.category()),
            setting.side() != Side.RULES, kind(option), lang.getOrDefault(prefix, key),
            lang.getOrDefault(prefix + ".tooltip", ""), option.defaultText(), setting.currentText(),
            range.map(Option.Range::min).orElse(""), range.map(Option.Range::max).orElse(""), maxLength(option), choices,
            choiceNames, list.map(ListOption::flavour), list.flatMap(ListOption::idKind), list.map(ListOption::maxEntries).orElse(0));
    }

    private static int maxLength(Option<?> option) {
        if (option instanceof TextOption text) {
            return text.maxLength();
        }
        return option instanceof ListOption<?> list ? list.maxLength() : 0;
    }

    private static OptionSchema.Kind kind(Option<?> option) {
        if (option instanceof BoolOption) {
            return OptionSchema.Kind.BOOL;
        }
        if (option instanceof IntOption) {
            return OptionSchema.Kind.INTEGER;
        }
        if (option instanceof DoubleOption) {
            return OptionSchema.Kind.DECIMAL;
        }
        if (option instanceof TextOption) {
            return OptionSchema.Kind.TEXT;
        }
        return option instanceof ChoiceOption<?> ? OptionSchema.Kind.CHOICE : OptionSchema.Kind.LIST;
    }
}
