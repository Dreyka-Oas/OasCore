package oas.dreyka.oascore.config.sync.payload.schema;

import java.util.List;
import java.util.Optional;
import oas.dreyka.oascore.api.option.list.ListFlavour;

/** Described options ready for the tests. */
public final class TestSchemas {
    private static final int TEXT_LENGTH = 16;

    private TestSchemas() {
    }

    public static OptionSchema textList(String key, int maxEntries) {
        return new OptionSchema(key, "general", "General", false, OptionSchema.Kind.LIST, key, "", "[]", "[]", "", "",
            TEXT_LENGTH, List.of(), List.of(), Optional.of(ListFlavour.TEXT), Optional.empty(), maxEntries, Optional.empty());
    }

    public static OptionSchema emptyChoice(String key, boolean display) {
        return new OptionSchema(key, "general", "General", display, OptionSchema.Kind.CHOICE, "Sound", "",
            "harp", "harp", "", "", 0, List.of(), List.of());
    }

    public static OptionSchema option(ModSchema schema, String key) {
        return schema.options().stream().filter(option -> option.key().equals(key)).findFirst().orElseThrow();
    }

    public static List<String> keys(List<OptionSchema> options) {
        return options.stream().map(OptionSchema::key).toList();
    }
}
