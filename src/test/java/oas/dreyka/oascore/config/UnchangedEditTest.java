package oas.dreyka.oascore.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicInteger;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.fixture.settings.DemoSettings;
import oas.dreyka.oascore.config.fixture.FileSystemSupport;
import oas.dreyka.oascore.config.fixture.TestTexts;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Checks that an edit that changes nothing writes nothing. */
class UnchangedEditTest {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-10-14T10:00:00Z"), ZoneOffset.UTC);
    private static final FileTime LONG_AGO = FileTime.from(Instant.parse("2020-01-01T00:00:00Z"));

    @TempDir
    Path oasRoot;

    private ConfigRegistry registry;
    private final AtomicInteger rulesChanged = new AtomicInteger();

    @BeforeEach
    void defineDemo() {
        registry = new ConfigRegistry(oasRoot, true, CLOCK, TestTexts.NONE);
        new DemoSettings(registry.define("demo"));
        registry.events().onRulesChanged(settings -> rulesChanged.incrementAndGet());
    }

    @AfterEach
    void closeRegistry() throws IOException {
        registry.close();
    }

    @Test
    void unchangedEditDoesNotSave() throws IOException {
        registry.register("demo");
        Files.setLastModifiedTime(rulesFile(), LONG_AGO);
        String before = Files.readString(rulesFile());
        assertEquals(EditOutcome.accepted("48"), registry.edit("demo", "sleepDistance", "48", Side.RULES));
        assertEquals(LONG_AGO, Files.getLastModifiedTime(rulesFile()));
        assertEquals(before, Files.readString(rulesFile()));
        assertEquals(0, rulesChanged.get());
    }

    @Test
    void unchangedEditOnAHeldFileIsAcceptedAndWritesNothing() throws IOException {
        Files.createDirectories(oasRoot.resolve("demo"));
        Files.writeString(rulesFile(), "{ broken");
        FileSystemSupport.blockBackups(oasRoot);
        registry.register("demo");
        Files.setLastModifiedTime(rulesFile(), LONG_AGO);
        assertEquals(EditOutcome.accepted("48"), registry.edit("demo", "sleepDistance", "48", Side.RULES));
        assertEquals(LONG_AGO, Files.getLastModifiedTime(rulesFile()));
        assertEquals("{ broken", Files.readString(rulesFile()));
        assertEquals(0, rulesChanged.get());
    }

    @Test
    void realChangeIsSavedOnce() throws IOException {
        registry.register("demo");
        Files.setLastModifiedTime(rulesFile(), LONG_AGO);
        assertTrue(registry.edit("demo", "sleepDistance", "64", Side.RULES).isAccepted());
        assertNotEquals(LONG_AGO, Files.getLastModifiedTime(rulesFile()));
        assertTrue(Files.readString(rulesFile()).contains("\"sleepDistance\": 64"));
        assertEquals(1, rulesChanged.get());
    }

    private Path rulesFile() {
        return oasRoot.resolve("demo").resolve("demo.json");
    }
}
