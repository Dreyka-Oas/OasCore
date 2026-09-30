package oas.dreyka.oascore.config.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.DemoSettings;
import oas.dreyka.oascore.config.EditOutcome;
import oas.dreyka.oascore.config.TestTexts;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigSaveTest {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-09-28T10:00:00Z"), ZoneOffset.UTC);

    @TempDir
    Path oasRoot;

    private ConfigRegistry registry;

    @BeforeEach
    void defineDemo() throws IOException {
        registry = new ConfigRegistry(oasRoot, true, CLOCK, TestTexts.NONE);
        new DemoSettings(registry.define("demo"));
        Files.createDirectories(rules().getParent());
    }

    @AfterEach
    void closeRegistry() throws IOException {
        registry.close();
    }

    @Test
    void aHeldFileThatWasDeletedIsWrittenAtTheNextEdit() throws IOException {
        Files.writeString(rules(), "{ broken");
        Files.writeString(oasRoot.resolve("demo/backup"), "not a folder");
        registry.register("demo");
        Files.delete(rules());
        assertEquals(EditOutcome.accepted("64"), registry.edit("demo", "sleepDistance", "64", Side.RULES));
        assertTrue(Files.readString(rules()).contains("\"sleepDistance\": 64"));
    }

    @Test
    void anOldFileThatCannotMoveHoldsNothingThatWasReadFine() throws IOException {
        Files.writeString(rules(), "{\"general\": {\"sleepDistance\": 70}}");
        Files.writeString(oasRoot.resolve("demo.json"), "{\"general\": {\"sleepDistance\": 90}}");
        Files.writeString(oasRoot.resolve("demo/backup"), "not a folder");
        try (LogLines log = new LogLines()) {
            registry.register("demo");
            assertEquals(List.of("OasCore could not move the old settings file demo.json aside, it stays where it is"),
                log.startingWith("OasCore could not move"));
        }
        assertEquals(EditOutcome.accepted("64"), registry.edit("demo", "sleepDistance", "64", Side.RULES));
        assertTrue(Files.readString(rules()).contains("\"sleepDistance\": 64"));
    }

    @Test
    void anOldFileThatCannotMoveInLeavesTheDefaultsUnwritten() throws IOException {
        Files.writeString(oasRoot.resolve("demo.json"), "{\"general\": {\"sleepDistance\": 90}}");
        Set<PosixFilePermission> open = Files.getPosixFilePermissions(oasRoot);
        Files.setPosixFilePermissions(oasRoot, PosixFilePermissions.fromString("r-xr-xr-x"));
        try (LogLines log = new LogLines()) {
            registry.register("demo");
            assertEquals(List.of("demo has no demo.json yet, OasCore uses the defaults and writes nothing until the old file moves in"),
                log.startingWith("demo has no demo.json"));
        } finally {
            Files.setPosixFilePermissions(oasRoot, open);
        }
        assertTrue(Files.notExists(rules()));
    }

    private Path rules() {
        return oasRoot.resolve("demo/demo.json");
    }
}
