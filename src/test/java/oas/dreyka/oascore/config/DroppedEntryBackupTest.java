package oas.dreyka.oascore.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;
import oas.dreyka.oascore.api.TestOptions;
import oas.dreyka.oascore.api.option.list.IdKind;
import oas.dreyka.oascore.config.fixture.TestClock;
import oas.dreyka.oascore.config.fixture.TestTexts;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Checks that a file is copied before a bad list entry is dropped from it. */
class DroppedEntryBackupTest {
    private static final Clock CLOCK = TestClock.FIXED;

    @TempDir
    Path oasRoot;

    @Test
    void malformedListEntryIsCopiedBeforeSave() throws IOException {
        ConfigRegistry registry = new ConfigRegistry(oasRoot, true, CLOCK, TestTexts.NONE);
        TestOptions.wrap(registry.define("demo")).rules("general").idList("blocks", IdKind.BLOCK, List.of());
        String original = "{\"general\": {\"blocks\": [\"stone\", \"Bad Id\"]}}";
        Path file = Files.createDirectories(oasRoot.resolve("demo")).resolve("demo.json");
        Files.writeString(file, original);
        registry.register("demo");
        assertFalse(Files.readString(file).contains("Bad Id"));
        assertEquals(original, Files.readString(oasRoot.resolve("demo/backup/" + TestClock.FIRST_BACKUP)));
    }
}
