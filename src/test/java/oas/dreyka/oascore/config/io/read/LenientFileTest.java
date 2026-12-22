package oas.dreyka.oascore.config.io.read;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import oas.dreyka.oascore.api.TestOptions;
import oas.dreyka.oascore.api.option.list.IdKind;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.fixture.settings.DemoSettings;
import oas.dreyka.oascore.config.io.read.ConfigFileReader.Outcome;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static oas.dreyka.oascore.config.io.read.ReadOutcomes.problems;
import static oas.dreyka.oascore.config.io.read.ReadOutcomes.values;

/** Checks that what the JSON parser lets through is still reported. */
class LenientFileTest {
    @TempDir
    Path folder;

    @Test
    void duplicateKeyIsReported() throws IOException {
        Outcome outcome = read(DemoSettings.standalone().settings, "{\"general\": {\"sleepDistance\": 100, \"sleepDistance\": 20}}");
        assertEquals(Map.of("sleepDistance", 100), values(outcome));
        assertEquals(List.of("DUPLICATE_KEY sleepDistance"), problems(outcome));
    }

    @Test
    void duplicateKeyAcrossSectionsIsReported() throws IOException {
        Outcome outcome = read(DemoSettings.standalone().settings, "{\"general\": {\"sleepDistance\": 100}, \"sleepDistance\": 20}");
        assertEquals(Map.of("sleepDistance", 100), values(outcome));
        assertEquals(List.of("DUPLICATE_KEY sleepDistance"), problems(outcome));
    }

    @Test
    void unquotedListEntryIsReported() throws IOException {
        ModSettings settings = new ModSettings("demo");
        TestOptions.wrap(settings).rules("general").idList("blocks", IdKind.BLOCK, List.of());
        Outcome outcome = read(settings, "{\"general\": {\"blocks\": [stone, 'dirt', \"create:gear\"]}}");
        assertEquals(Map.of("blocks", List.of("minecraft:stone", "minecraft:dirt", "create:gear")), values(outcome));
        assertEquals(List.of("LOOSE_LIST_ENTRY blocks stone"), problems(outcome));
    }

    @Test
    void singleQuotedListEntryIsReported() throws IOException {
        ModSettings settings = new ModSettings("demo");
        TestOptions.wrap(settings).rules("general").idList("blocks", IdKind.BLOCK, List.of());
        Outcome outcome = read(settings, "{\"general\": {\"blocks\": [\"stone\", 'dirt'] // kept\n}}");
        assertEquals(Map.of("blocks", List.of("minecraft:stone", "minecraft:dirt")), values(outcome));
        assertEquals(List.of("LOOSE_LIST_ENTRY blocks 'dirt'"), problems(outcome));
    }

    private Outcome read(ModSettings settings, String json) throws IOException {
        return ReadOutcomes.read(folder, settings, json);
    }
}
