package oas.dreyka.oascore.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import oas.dreyka.oascore.api.option.IntOption;
import oas.dreyka.oascore.api.option.ListOption;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.fixture.settings.DemoSettings;
import oas.dreyka.oascore.config.io.read.ConfigFileReader;
import oas.dreyka.oascore.config.io.read.ConfigFileReader.Found;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Checks that a renamed option still reads its former key. */
class FormerKeyTest {
    private final OasOptions options = TestOptions.wrap(new ModSettings("demo"));

    @Test
    void renamedFromLeadsTheFormerKeyToTheNewOne() {
        DemoSettings demo = DemoSettings.standalone();
        assertEquals(List.of("sleeperCap"), demo.maxSleepers.formerKeys());
        assertEquals(Map.of("sleeperCap", "maxSleepers"), demo.settings.formerKeys(Side.RULES));
    }

    @Test
    void aFormerKeyCannotBeACurrentKey() {
        ModSettings settings = new ModSettings("demo");
        new DemoSettings(settings).enabled.renamedFrom("nameTag");
        assertThrows(IllegalStateException.class, settings::checkFormerKeys);
    }

    @ParameterizedTest
    @ValueSource(strings = {"max_sleepers_per_chunk", "max-sleepers-per-chunk", "limits.maxSleepers", "MaxSleepersPerChunk"})
    void aLegacyFormerKeyCarriesTheStoredValueOver(String formerKey, @TempDir Path folder) throws IOException {
        ModSettings settings = new ModSettings("demo");
        IntOption perChunk = TestOptions.wrap(settings).rules("limits").integer("maxSleepersPerChunk", 4, 1, 64)
            .renamedFrom(formerKey);
        Path file = folder.resolve("demo.json");
        Files.writeString(file, "{\"limits\": {\"" + formerKey + "\": 12}}");
        Found<?> found = ConfigFileReader.read(file, settings, Side.RULES).found().get(0);
        assertEquals(perChunk.key(), found.setting().key());
        assertEquals(12, found.value());
    }

    @ParameterizedTest
    @ValueSource(strings = {"9lives", "max sleepers", "max/sleepers"})
    void aFormerKeyStartsWithALetterAndHoldsNoSpaceOrSlash(String formerKey) {
        IllegalArgumentException refused = assertThrows(IllegalArgumentException.class,
            () -> options.rules("general").bool("enabled", true).renamedFrom(formerKey));
        assertEquals("former key " + formerKey + " must start with a letter, then only letters, digits, underscores, dashes or dots",
            refused.getMessage());
    }

    @Test
    void aRenamedListKeepsItsStoredValue(@TempDir Path folder) throws IOException {
        ModSettings settings = new ModSettings("demo");
        ListOption<Integer> levels = TestOptions.wrap(settings).rules("limits").integerList("levels", List.of(1), 0, 10)
            .renamedFrom("oldLevels", "olderLevels");
        assertEquals(List.of("oldLevels", "olderLevels"), levels.formerKeys());
        Path file = folder.resolve("demo.json");
        Files.writeString(file, "{\"limits\": {\"olderLevels\": [4, 5]}}");
        Found<?> found = ConfigFileReader.read(file, settings, Side.RULES).found().get(0);
        assertEquals("levels", found.setting().key());
        assertEquals(List.of(4, 5), found.value());
    }
}
