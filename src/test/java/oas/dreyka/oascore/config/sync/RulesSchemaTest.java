package oas.dreyka.oascore.config.sync;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;
import oas.dreyka.oascore.api.OptionGroup;
import oas.dreyka.oascore.api.TestOptions;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.fixture.settings.DemoSettings;
import oas.dreyka.oascore.config.fixture.GameBoot;
import oas.dreyka.oascore.config.fixture.TestTexts;
import oas.dreyka.oascore.config.storage.LogLines;
import oas.dreyka.oascore.config.sync.payload.schema.ModSchema;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static oas.dreyka.oascore.config.fixture.TestLetters.HEAVY_TEXT;

/** Checks that a mod too big to send is left out and named once. */
class RulesSchemaTest {
    private static final int HEAVY_OPTIONS = 30;
    @TempDir
    Path folder;

    private ConfigRegistry registry;

    @BeforeAll
    static void bootstrap() {
        GameBoot.start();
    }

    @BeforeEach
    void registerDemo() {
        registry = new ConfigRegistry(folder, true, Clock.systemUTC(), TestTexts.NONE);
        new DemoSettings(registry.define("demo"));
        registry.register("demo");
    }

    @AfterEach
    void closeRegistry() throws IOException {
        registry.close();
    }

    @Test
    void aModPastTheBudgetIsLeftOutOfTheSchemaAnOperatorGets() {
        registerHeavy("heavy");
        List<ModSchema> sent = RuleEdits.rulesSchema(RuleEdits.withRules(registry), TestTexts.NONE, "en_us").mods();

        assertEquals(List.of("demo"), sent.stream().map(ModSchema::modId).toList());
    }

    @Test
    void twoScreenOpeningsSayOnceThatAModIsLeftOut() {
        registerHeavy("heavy_twice");
        List<String> lines = warningsAbout("heavy_twice", () -> {
            RuleEdits.rulesSchema(RuleEdits.withRules(registry), TestTexts.NONE, "en_us");
            RuleEdits.rulesSchema(RuleEdits.withRules(registry), TestTexts.NONE, "en_us");
        });

        assertEquals(List.of("heavy_twice is left out of the rules screen, its settings do not fit in one packet"), lines);
    }

    private void registerHeavy(String modId) {
        OptionGroup general = TestOptions.wrap(registry.define(modId)).rules("general");
        for (int index = 0; index < HEAVY_OPTIONS; index++) {
            general.text("motd" + index, HEAVY_TEXT, HEAVY_TEXT.length());
        }
        registry.register(modId);
    }

    private static List<String> warningsAbout(String modId, Runnable action) {
        try (LogLines log = new LogLines()) {
            action.run();
            return log.lines().stream().filter(line -> line.contains(modId)).toList();
        }
    }
}
