package oas.dreyka.oascore.config.io.write;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.StringJoiner;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.api.option.BoolOption;
import oas.dreyka.oascore.api.option.ChoiceOption;
import oas.dreyka.oascore.api.option.FlagsOption;
import oas.dreyka.oascore.api.option.IntOption;
import oas.dreyka.oascore.api.option.ListOption;
import oas.dreyka.oascore.api.option.Option;
import oas.dreyka.oascore.api.option.TextOption;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.ModTexts;
import oas.dreyka.oascore.config.Setting;
import oas.dreyka.oascore.config.io.ConfigPaths;

/** Writes the text file that explains each setting of a mod. */
public final class ExplanationWriter {
    private static final String PARAGRAPH_END = "\n\n";

    private ExplanationWriter() {
    }

    public static String render(ModSettings settings, List<Side> sides, String modName, English english) {
        Texts texts = new Texts(settings.modId(), english.mod(), english.oas());
        StringBuilder out = new StringBuilder();
        out.append("# ").append(texts.oas("oascore.explain.title", modName)).append(PARAGRAPH_END);
        out.append(texts.oas("oascore.explain.intro", modName)).append("\n");
        for (Side side : sides) {
            String fileName = ConfigPaths.fileName(settings.modId(), side);
            for (String category : settings.categories(side)) {
                String title = texts.mod("category." + category, category);
                out.append("\n## ").append(texts.oas("oascore.explain.category", title, fileName)).append(PARAGRAPH_END);
                settings.settings(side).stream()
                    .filter(setting -> setting.category().equals(category))
                    .forEach(setting -> out.append(line(setting, texts)).append("\n"));
            }
        }
        if (sides.contains(Side.LOCAL)) {
            out.append("\n").append(texts.oas("oascore.explain.local", ConfigPaths.fileName(settings.modId(), Side.LOCAL)))
                .append("\n");
        }
        return out.toString();
    }

    private static String line(Setting<?> setting, Texts texts) {
        Option<?> option = setting.option();
        String key = option.key();
        String nameKey = "config." + key;
        String description = texts.mod(ModTexts.tooltipKey(nameKey), texts.mod(nameKey, key));
        StringJoiner line = new StringJoiner(" ");
        line.add("- `" + key + "`: " + sentence(description));
        line.add(type(option, texts));
        line.add(texts.oas("oascore.explain.default", option.defaultText()));
        option.range().ifPresent(range -> line.add(range(range, texts)));
        return line.toString();
    }

    private static String range(Option.Range range, Texts texts) {
        if (range.min().isEmpty()) {
            return texts.oas("oascore.explain.at_most", range.max());
        }
        if (range.max().isEmpty()) {
            return texts.oas("oascore.explain.at_least", range.min());
        }
        return texts.oas("oascore.explain.range", range.min(), range.max());
    }

    private static String type(Option<?> option, Texts texts) {
        if (option instanceof TextOption text) {
            return texts.oas("oascore.explain.type.text", text.maxLength());
        }
        if (option instanceof ChoiceOption<?> choice) {
            return texts.oas("oascore.explain.type.choice", String.join(", ", choice.names()));
        }
        if (option instanceof ListOption<?> list) {
            return listType(list, texts);
        }
        if (option instanceof FlagsOption<?> flags) {
            return texts.oas("oascore.explain.type.flags", String.join(", ", flags.names()));
        }
        if (option instanceof BoolOption) {
            return texts.oas("oascore.explain.type.bool");
        }
        return texts.oas(option instanceof IntOption ? "oascore.explain.type.integer" : "oascore.explain.type.decimal");
    }

    private static String listType(ListOption<?> list, Texts texts) {
        return switch (list.flavour()) {
            case TEXT -> texts.oas("oascore.explain.type.list.text", list.maxLength(), list.maxEntries());
            case INTEGER -> texts.oas("oascore.explain.type.list.integer", list.entryRange().min(), list.entryRange().max(), list.maxEntries());
            case DECIMAL -> texts.oas("oascore.explain.type.list.decimal", list.entryRange().min(), list.entryRange().max(), list.maxEntries());
            case ID -> texts.oas("oascore.explain.type.list." + list.idKind().orElseThrow().name().toLowerCase(Locale.ROOT), list.maxEntries());
        };
    }

    private static String sentence(String text) {
        return text.endsWith(".") || text.endsWith("!") || text.endsWith("?") ? text : text + ".";
    }

    /** The English texts of the mod and of OasCore the explanation is written with. */
    public record English(Map<String, String> mod, Map<String, String> oas) {
    }

    private record Texts(String modId, Map<String, String> modEnglish, Map<String, String> oasEnglish) {
        String mod(String suffix, String fallback) {
            return modEnglish.getOrDefault(modId + "." + suffix, fallback);
        }

        String oas(String key, Object... args) {
            return String.format(Locale.ROOT, oasEnglish.getOrDefault(key, key), args);
        }
    }
}
