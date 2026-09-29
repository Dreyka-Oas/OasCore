package oas.dreyka.oascore.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.api.option.Refusal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigRegistryEditTest {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-09-28T10:00:00Z"), ZoneOffset.UTC);

    @TempDir
    Path oasRoot;

    private ConfigRegistry registry;
    private DemoSettings demo;

    @BeforeEach
    void registerDemo() {
        registry = new ConfigRegistry(oasRoot, true, CLOCK, TestTexts.NONE);
        demo = new DemoSettings(registry.define("demo"));
        registry.register("demo");
    }

    @AfterEach
    void closeRegistry() throws IOException {
        registry.close();
    }

    @Test
    void anEditThatCannotBeWrittenStaysInUseAndSaysSo() throws IOException {
        Path folder = oasRoot.resolve("demo");
        Set<PosixFilePermission> open = Files.getPosixFilePermissions(folder);
        Files.setPosixFilePermissions(folder, PosixFilePermissions.fromString("r-xr-xr-x"));
        try {
            EditOutcome outcome = registry.edit("demo", "sleepDistance", "64", Side.RULES);
            assertEquals(EditOutcome.refused("64", Refusal.of(Refusal.Reason.NOT_SAVED)), outcome);
        } finally {
            Files.setPosixFilePermissions(folder, open);
        }
        assertEquals(64, demo.sleepDistance.get());
    }

    @Test
    void anEditThatChangesNothingIsNeitherSavedNorAnnounced() throws IOException {
        List<String> announced = new ArrayList<>();
        registry.events().onRulesChanged(settings -> announced.add(settings.modId()));
        Path rules = oasRoot.resolve("demo/demo.json");
        assertEquals(EditOutcome.accepted("64"), registry.edit("demo", "sleepDistance", "64", Side.RULES));
        Files.delete(rules);
        assertEquals(EditOutcome.accepted("64"), registry.edit("demo", "sleepDistance", "64", Side.RULES));
        assertFalse(Files.exists(rules));
        assertEquals(List.of("demo"), announced);
    }
}
