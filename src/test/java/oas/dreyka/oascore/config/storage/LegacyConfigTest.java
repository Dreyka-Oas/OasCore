package oas.dreyka.oascore.config.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.Optional;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.fixture.TestClock;
import oas.dreyka.oascore.config.io.ConfigPaths;
import oas.dreyka.oascore.config.io.LoadReport;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Checks where the single file of older versions goes. */
class LegacyConfigTest {
    private final Clock clock = TestClock.FIXED;

    @TempDir
    Path oasRoot;

    @Test
    void theOldFileMovesIntoTheModFolder() throws IOException {
        ConfigPaths paths = ConfigPaths.of(oasRoot, "demo");
        Files.writeString(paths.legacy(), "{\"sleepDistance\": 70}");
        Optional<LoadReport.Problem> moved = LegacyConfig.moveIntoFolder(paths, clock);
        assertEquals("{\"sleepDistance\": 70}", Files.readString(paths.file(Side.RULES)));
        assertFalse(Files.exists(paths.legacy()));
        assertEquals(new LoadReport.Problem(LoadReport.Kind.LEGACY_MOVED, "demo.json", Path.of("demo", "demo.json").toString()), moved.orElseThrow());
    }

    @Test
    void theOldFileGoesToTheBackupsWhenTheNewOneExists() throws IOException {
        ConfigPaths paths = ConfigPaths.of(oasRoot, "demo");
        Files.createDirectories(paths.directory());
        Files.writeString(paths.file(Side.RULES), "{}");
        Files.writeString(paths.legacy(), "{\"sleepDistance\": 70}");
        LegacyConfig.moveIntoFolder(paths, clock);
        assertEquals("{}", Files.readString(paths.file(Side.RULES)));
        assertEquals("{\"sleepDistance\": 70}", Files.readString(paths.backups().resolve(TestClock.FIRST_BACKUP)));
    }

    @Test
    void nothingMovesWithoutAnOldFile() throws IOException {
        assertEquals(Optional.empty(), LegacyConfig.moveIntoFolder(ConfigPaths.of(oasRoot, "demo"), clock));
    }
}
