package oas.dreyka.oascore.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.api.option.Refusal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigRegistryHoldTest {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-09-28T10:00:00Z"), ZoneOffset.UTC);
    private static final ModTexts TEXTS = new ModTexts() {
        @Override
        public String name(String modId) {
            return "Demo";
        }

        @Override
        public Map<String, String> lang(String modId, String languageCode) {
            return Map.of();
        }
    };
    private static final EditOutcome NOT_SAVED = EditOutcome.refused("64", Refusal.of(Refusal.Reason.NOT_SAVED));
    private static final String LEGACY = "{\"general\": {\"sleepDistance\": 70}}";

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
    void aFileThatCouldNotBeBackedUpIsNeverOverwrittenByAnEdit() throws IOException {
        registerWithBlockedBackup();
        assertEquals(NOT_SAVED, registry.edit("demo", "sleepDistance", "64", Side.RULES));
        assertEquals(64, demo.sleepDistance.get());
        assertEquals("{ broken", Files.readString(rulesPath()));
    }

    @Test
    void aHandRepairOfAHeldFileLetsTheNextEditBeSaved() throws Exception {
        registerWithBlockedBackup();
        CountDownLatch repaired = new CountDownLatch(1);
        registry.events().onRulesChanged(settings -> repaired.countDown());
        Files.writeString(rulesPath(), "{\"general\": {\"sleepDistance\": 99}}");
        assertTrue(repaired.await(5, TimeUnit.SECONDS));
        assertTrue(registry.edit("demo", "sleepDistance", "64", Side.RULES).isAccepted());
        assertTrue(Files.readString(rulesPath()).contains("\"sleepDistance\": 64"));
    }

    @Test
    void anOldFileThatCouldNotMoveStaysForTheNextStart() throws IOException {
        Files.createDirectories(oasRoot.resolve("demo"));
        Files.writeString(oasRoot.resolve("demo.json"), LEGACY);
        Set<PosixFilePermission> open = Files.getPosixFilePermissions(oasRoot);
        Files.setPosixFilePermissions(oasRoot, PosixFilePermissions.fromString("r-xr-xr-x"));
        try {
            registry.register("demo");
            assertEquals(NOT_SAVED, registry.edit("demo", "sleepDistance", "64", Side.RULES));
        } finally {
            Files.setPosixFilePermissions(oasRoot, open);
        }
        assertEquals(LEGACY, Files.readString(oasRoot.resolve("demo.json")));
        assertFalse(Files.exists(rulesPath()));
        try (ConfigRegistry nextStart = new ConfigRegistry(oasRoot, true, CLOCK, TEXTS)) {
            DemoSettings restarted = new DemoSettings(nextStart.define("demo"));
            nextStart.register("demo");
            assertEquals(70, restarted.sleepDistance.get());
        }
    }

    private void registerWithBlockedBackup() throws IOException {
        Files.createDirectories(oasRoot.resolve("demo"));
        Files.writeString(rulesPath(), "{ broken");
        Files.writeString(oasRoot.resolve("demo/backup"), "not a folder");
        registry.register("demo");
    }

    private Path rulesPath() {
        return oasRoot.resolve("demo").resolve("demo.json");
    }
}
