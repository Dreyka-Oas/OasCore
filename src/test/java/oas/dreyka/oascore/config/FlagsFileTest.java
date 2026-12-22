package oas.dreyka.oascore.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.Map;
import java.util.Set;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.config.fixture.settings.FlagSettings;
import oas.dreyka.oascore.config.fixture.settings.FlagSettings.Way;
import oas.dreyka.oascore.config.fixture.TestTexts;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Checks that edited lines of flags are saved and read back. */
class FlagsFileTest {
    @TempDir
    Path oasRoot;

    @Test
    void editedLinesAreSavedAndReadAgainAtTheNextStart() throws IOException {
        try (ConfigRegistry registry = registry()) {
            register(registry);
            assertEquals(EditOutcome.accepted("natural,egg"), registry.edit("flags", "rules/minecraft:zombie", "egg,natural", Side.RULES));
            assertEquals(EditOutcome.accepted("none"), registry.edit("flags", "rules/minecraft:allay", "none", Side.RULES));
        }

        assertEquals(JsonParser.parseString("{\"minecraft:allay\":[],\"minecraft:zombie\":[\"natural\",\"egg\"]}"), savedRules());
        try (ConfigRegistry registry = registry()) {
            assertEquals(Map.of("minecraft:allay", Set.of(), "minecraft:zombie", Set.of(Way.NATURAL, Way.EGG)), register(registry).rules.get());
        }
    }

    @Test
    void aRefusedLineChangesNeitherTheValueNorTheFile() throws IOException {
        try (ConfigRegistry registry = registry()) {
            FlagSettings flags = register(registry);

            EditOutcome outcome = registry.edit("flags", "rules/minecraft:nobody", "all", Side.RULES);

            assertEquals(EditOutcome.refused("inherited", Refusal.of(Refusal.Reason.UNKNOWN_OPTION)), outcome);
            assertEquals(Map.of(), flags.rules.get());
            assertEquals(new JsonObject(), savedRules());
        }
    }

    private ConfigRegistry registry() {
        return new ConfigRegistry(oasRoot, true, Clock.systemUTC(), TestTexts.NONE);
    }

    private static FlagSettings register(ConfigRegistry registry) {
        FlagSettings flags = new FlagSettings(registry.define("flags"));
        registry.register("flags");
        return flags;
    }

    private JsonObject savedRules() throws IOException {
        return JsonParser.parseString(Files.readString(oasRoot.resolve("flags/flags.json")))
            .getAsJsonObject().getAsJsonObject("general").getAsJsonObject("rules");
    }
}
