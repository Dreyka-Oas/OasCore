package oas.dreyka.oascore.config.sync;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import oas.dreyka.oascore.api.OptionGroup;
import oas.dreyka.oascore.api.TestOptions;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.fixture.DemoSettings;
import oas.dreyka.oascore.config.fixture.TestTexts;
import oas.dreyka.oascore.config.sync.payload.ModSchema;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.Appender;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.Logger;
import org.apache.logging.log4j.core.appender.AbstractAppender;
import org.apache.logging.log4j.core.config.Property;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RulesSchemaTest {
    private static final int HEAVY_OPTIONS = 30;
    private static final String HEAVY_TEXT = "\u4e00".repeat(8_000);

    @TempDir
    Path folder;

    private ConfigRegistry registry;

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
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
        List<ModSchema> sent = RuleEdits.rulesSchema(registry, TestTexts.NONE, "en_us").mods();

        assertEquals(List.of("demo"), sent.stream().map(ModSchema::modId).toList());
    }

    @Test
    void twoScreenOpeningsSayOnceThatAModIsLeftOut() {
        registerHeavy("heavy_twice");
        List<String> lines = warningsAbout("heavy_twice", () -> {
            RuleEdits.rulesSchema(registry, TestTexts.NONE, "en_us");
            RuleEdits.rulesSchema(registry, TestTexts.NONE, "en_us");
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
        List<String> lines = new CopyOnWriteArrayList<>();
        Logger logger = (Logger) LogManager.getLogger("OasCore");
        Appender appender = new AbstractAppender("rules-schema-test", null, null, true, Property.EMPTY_ARRAY) {
            @Override
            public void append(LogEvent event) {
                String line = event.getMessage().getFormattedMessage();
                if (line.contains(modId)) {
                    lines.add(line);
                }
            }
        };
        appender.start();
        logger.addAppender(appender);
        try {
            action.run();
        } finally {
            logger.removeAppender(appender);
        }
        return lines;
    }
}
