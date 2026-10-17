package oas.dreyka.oascore.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.sun.nio.file.ExtendedOpenOption;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.config.fixture.DemoSettings;
import oas.dreyka.oascore.config.fixture.FileSystemSupport;
import oas.dreyka.oascore.config.fixture.TestTexts;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;

class LegacyMoveBlockedTest {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-09-28T10:00:00Z"), ZoneOffset.UTC);
    private static final EditOutcome NOT_SAVED = EditOutcome.refused("64", Refusal.of(Refusal.Reason.NOT_SAVED));
    private static final String LEGACY = "{\"general\": {\"sleepDistance\": 70}}";

    @TempDir
    Path oasRoot;

    private ConfigRegistry registry;
    private DemoSettings demo;

    @BeforeEach
    void defineDemo() {
        registry = new ConfigRegistry(oasRoot, true, CLOCK, TestTexts.NONE);
        demo = new DemoSettings(registry.define("demo"));
    }

    @AfterEach
    void closeRegistry() throws IOException {
        registry.close();
    }

    @Test
    void anOldFileInAFolderWithoutWriteRightsStaysForTheNextStart() throws IOException {
        writeLegacy();
        FileSystemSupport.assumePosix(oasRoot);
        Set<PosixFilePermission> open = Files.getPosixFilePermissions(oasRoot);
        Files.setPosixFilePermissions(oasRoot, PosixFilePermissions.fromString("r-xr-xr-x"));
        try {
            FileSystemSupport.assumeWritesRefused(oasRoot);
            startAndEdit();
        } finally {
            Files.setPosixFilePermissions(oasRoot, open);
        }
        checkKeptForTheNextStart();
    }

    @Test
    @EnabledOnOs(OS.WINDOWS)
    void anOldFileHeldOpenByAnotherProgramStaysForTheNextStart() throws IOException {
        writeLegacy();
        try (FileChannel held = FileChannel.open(legacy(), StandardOpenOption.READ, ExtendedOpenOption.NOSHARE_DELETE)) {
            startAndEdit();
        }
        checkKeptForTheNextStart();
    }

    private void writeLegacy() throws IOException {
        Files.createDirectories(oasRoot.resolve("demo"));
        Files.writeString(legacy(), LEGACY);
    }

    private void startAndEdit() throws IOException {
        registry.register("demo");
        List<Integer> heard = new CopyOnWriteArrayList<>();
        demo.sleepDistance.onChange(() -> heard.add(demo.sleepDistance.get()));
        registry.events().onRulesChanged(settings -> heard.add(demo.sleepDistance.get()));
        assertEquals(NOT_SAVED, registry.edit("demo", "sleepDistance", "64", Side.RULES));
        assertEquals(List.of(64, 64), heard);
    }

    private void checkKeptForTheNextStart() throws IOException {
        assertEquals(LEGACY, Files.readString(legacy()));
        assertFalse(Files.exists(oasRoot.resolve("demo").resolve("demo.json")));
        try (ConfigRegistry nextStart = new ConfigRegistry(oasRoot, true, CLOCK, TestTexts.NONE)) {
            DemoSettings restarted = new DemoSettings(nextStart.define("demo"));
            nextStart.register("demo");
            assertEquals(70, restarted.sleepDistance.get());
        }
    }

    private Path legacy() {
        return oasRoot.resolve("demo.json");
    }
}
