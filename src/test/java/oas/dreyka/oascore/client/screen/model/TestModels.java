package oas.dreyka.oascore.client.screen.model;

import java.util.List;
import java.util.Optional;
import oas.dreyka.oascore.api.option.FlagLine;
import oas.dreyka.oascore.client.sync.SettingEditor;
import oas.dreyka.oascore.config.sync.payload.schema.ModSchema;
import oas.dreyka.oascore.config.sync.payload.schema.OptionSchema;

/** Mods and options as the screen model gets them, for its tests. */
final class TestModels {
    static final SettingEditor RULES = (modId, key, text, done) -> {
    };
    static final SettingEditor DISPLAY = (modId, key, text, done) -> {
    };

    private TestModels() {
    }

    static OptionSchema line(String id, String parent) {
        return new OptionSchema("rules/" + id, "general", "General", false, OptionSchema.Kind.FLAGS, id, "", "inherited",
            "inherited", "", "", 0, List.of("egg"), List.of("Egg"), Optional.empty(), Optional.empty(), 0,
            Optional.of(new FlagLine(id, parent, id, "general")));
    }

    static ModSchema mod(String modId, String name, OptionSchema... options) {
        return new ModSchema(modId, name, List.of(options));
    }

    static OptionSchema rule(String key) {
        return option(key, false);
    }

    static OptionSchema display(String key) {
        return option(key, true);
    }

    static OptionSchema number(String key, String current, String min, String max) {
        return new OptionSchema(key, "general", "General", false, OptionSchema.Kind.DECIMAL, key, "", "48", current,
            min, max, 0, List.of(), List.of());
    }

    static OptionSchema choice(String key, List<String> choices, List<String> names) {
        return new OptionSchema(key, "general", "General", false, OptionSchema.Kind.CHOICE, key, "", "a", "a", "", "",
            0, choices, names);
    }

    static OptionSchema text(String key, int maxLength) {
        return new OptionSchema(key, "general", "General", false, OptionSchema.Kind.TEXT, key, "", "", "", "", "",
            maxLength, List.of(), List.of());
    }

    static OptionSchema option(String key, boolean display) {
        return new OptionSchema(key, "general", "General", display, OptionSchema.Kind.INTEGER, key, "", "1", "1",
            "", "", 0, List.of(), List.of());
    }
}
