package oas.dreyka.oascore.config.io.read;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import oas.dreyka.oascore.api.OptionGroup;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.api.TestOptions;
import oas.dreyka.oascore.api.option.list.IdKind;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.io.read.ConfigFileReader.Outcome;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static oas.dreyka.oascore.config.io.read.ReadOutcomes.problems;
import static oas.dreyka.oascore.config.io.read.ReadOutcomes.values;

/** Checks lists edited by hand with mistakes in them. */
class ConfigFileListsTest {
    @TempDir
    Path folder;

    @Test
    void aHandEditedListKeepsItsValidEntriesAndReportsTheRest() throws IOException {
        ModSettings settings = new ModSettings("demo");
        TestOptions.wrap(settings).rules("general").idList("blocks", IdKind.BLOCK, List.of());
        Path file = folder.resolve("demo.json");
        Files.writeString(file, "{\"general\": {\"blocks\": [\"stone\", \"Bad Id\", \"create:gear\", \"stone\"]}}");
        Outcome outcome = ConfigFileReader.read(file, settings, Side.RULES);
        assertEquals(Map.of("blocks", List.of("minecraft:stone", "create:gear")), values(outcome));
        assertEquals(List.of("DROPPED_LIST_ENTRY blocks [\"minecraft:stone\",\"create:gear\"]"), problems(outcome));
    }

    @Test
    void anEntryOfTheWrongTypeIsDroppedAndTheOthersKept() throws IOException {
        ModSettings settings = new ModSettings("demo");
        OptionGroup general = TestOptions.wrap(settings).rules("general");
        general.idList("blocks", IdKind.BLOCK, List.of());
        general.integerList("levels", List.of(), 0, 10);
        Path file = folder.resolve("demo.json");
        Files.writeString(file, "{\"general\": {\"blocks\": [\"stone\", 5, \"create:gear\"], \"levels\": [1, \"x\", 3]}}");
        Outcome outcome = ConfigFileReader.read(file, settings, Side.RULES);
        assertEquals(Map.of("blocks", List.of("minecraft:stone", "create:gear"), "levels", List.of(1, 3)), values(outcome));
        assertEquals(List.of("DROPPED_LIST_ENTRY blocks [\"minecraft:stone\",\"create:gear\"]", "DROPPED_LIST_ENTRY levels [1,3]"),
            problems(outcome));
    }

    @Test
    void aListOfTheWrongTypeNamesWhatWasExpected() throws IOException {
        ModSettings settings = new ModSettings("demo");
        TestOptions.wrap(settings).rules("general").integerList("levels", List.of(), 0, 10);
        Path file = folder.resolve("demo.json");
        Files.writeString(file, "{\"general\": {\"levels\": 3}}");
        assertEquals(List.of("WRONG_TYPE levels a list of whole numbers"), problems(ConfigFileReader.read(file, settings, Side.RULES)));
    }
}
