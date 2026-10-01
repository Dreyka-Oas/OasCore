package oas.dreyka.oascore.config;

import oas.dreyka.oascore.config.fixture.DemoSettings;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.config.io.ConfigFileWriter;
import oas.dreyka.oascore.config.io.LoadReport;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigRegistryTest {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-09-28T10:00:00Z"), ZoneOffset.UTC);
    private static final ModTexts TEXTS = new ModTexts() {
        @Override
        public String name(String modId) {
            return "Demo";
        }

        @Override
        public Map<String, String> lang(String modId, String languageCode) {
            return Map.of("demo.config.sleepDistance.tooltip", "How far a mob must be from every player before it falls asleep.");
        }
    };

    @TempDir
    Path oasRoot;

    private ConfigRegistry registry;
    private DemoSettings demo;

    @BeforeEach
    void defineDemo() {
        registry = new ConfigRegistry(oasRoot, true, CLOCK, TEXTS);
        demo = new DemoSettings(registry.define("demo"));
    }

    @AfterEach
    void closeRegistry() throws IOException {
        registry.close();
    }

    @Test
    void registeringWritesTheDefaultsAndTheExplanation() throws IOException {
        registry.register("demo");
        assertEquals(ConfigFileWriter.render(demo.settings, Side.RULES), rulesFile());
        assertTrue(Files.exists(oasRoot.resolve("demo/demo-client.json")));
        assertTrue(Files.readString(oasRoot.resolve("demo/demo.md")).contains("`sleepDistance`: How far a mob"));
    }

    @Test
    void anExistingFileIsReadThenCompleted() throws IOException {
        Files.createDirectories(oasRoot.resolve("demo"));
        Files.writeString(oasRoot.resolve("demo/demo.json"), "{\"general\": {\"sleepDistance\": 100}}");
        registry.register("demo");
        assertEquals(100, demo.sleepDistance.get());
        assertTrue(rulesFile().contains("\"nameTag\": \"Sleepy\""));
    }

    @Test
    void anAcceptedEditIsSavedAndAnnounced() throws Exception {
        List<String> announced = new ArrayList<>();
        registry.events().onRulesChanged(settings -> announced.add(settings.modId()));
        registry.register("demo");
        assertTrue(registry.edit("demo", "sleepDistance", "64", Side.RULES).isAccepted());
        assertEquals(64, demo.sleepDistance.get());
        assertTrue(rulesFile().contains("\"sleepDistance\": 64"));
        TimeUnit.SECONDS.sleep(1);
        assertEquals(List.of("demo"), announced);
    }

    @Test
    void aRefusedEditChangesNothing() throws IOException {
        registry.register("demo");
        EditOutcome outcome = registry.edit("demo", "sleepDistance", "999", Side.RULES);
        assertEquals(Optional.of(Refusal.of(Refusal.Reason.OUT_OF_BOUNDS, "8", "256")), outcome.refusal());
        assertEquals("48", outcome.currentText());
        assertTrue(rulesFile().contains("\"sleepDistance\": 48"));
    }

    @Test
    void anEditOnTheWrongSideIsAnUnknownOption() {
        registry.register("demo");
        EditOutcome outcome = registry.edit("demo", "showParticles", "false", Side.RULES);
        assertEquals(Refusal.Reason.UNKNOWN_OPTION, outcome.refusal().orElseThrow().reason());
    }

    @Test
    void theOldSingleFileMovesIntoTheFolder() throws IOException {
        Files.writeString(oasRoot.resolve("demo.json"), "{\"general\": {\"sleepDistance\": 70}}");
        registry.register("demo");
        assertEquals(70, demo.sleepDistance.get());
        assertFalse(Files.exists(oasRoot.resolve("demo.json")));
        assertEquals(LoadReport.Kind.LEGACY_MOVED, registry.lastRulesReport("demo").orElseThrow().problems().getFirst().kind());
    }

    @Test
    void aModIsDefinedAndRegisteredOnlyOnce() {
        assertThrows(IllegalStateException.class, () -> registry.define("demo"));
        assertThrows(IllegalStateException.class, () -> registry.register("other"));
        registry.register("demo");
        assertThrows(IllegalStateException.class, () -> registry.register("demo"));
    }

    @Test
    void aThrowingListenerDoesNotStopTheOthersOrTheEdit() {
        List<String> announced = new ArrayList<>();
        registry.events().onRulesChanged(settings -> {
            throw new NoClassDefFoundError("net/minecraft/client/Minecraft");
        });
        registry.events().onRulesChanged(settings -> announced.add(settings.modId()));
        registry.register("demo");
        EditOutcome outcome = registry.edit("demo", "sleepDistance", "64", Side.RULES);
        assertTrue(outcome.isAccepted());
        assertEquals(List.of("demo"), announced);
    }

    @Test
    void aServerWritesNoDisplayFile() throws IOException {
        try (ConfigRegistry server = new ConfigRegistry(oasRoot.resolve("server"), false, CLOCK, TEXTS)) {
            new DemoSettings(server.define("demo"));
            server.register("demo");
            assertTrue(Files.exists(oasRoot.resolve("server/demo/demo.json")));
            assertFalse(Files.exists(oasRoot.resolve("server/demo/demo-client.json")));
        }
    }

    private String rulesFile() throws IOException {
        return Files.readString(oasRoot.resolve("demo/demo.json"));
    }
}
