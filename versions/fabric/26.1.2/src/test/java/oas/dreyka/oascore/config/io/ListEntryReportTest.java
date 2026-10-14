package oas.dreyka.oascore.config.io;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import oas.dreyka.oascore.api.OptionGroup;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.api.TestOptions;
import oas.dreyka.oascore.api.option.ListOption;
import oas.dreyka.oascore.api.option.list.IdKind;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.Slot;
import oas.dreyka.oascore.config.io.ConfigFileReader.Outcome;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ListEntryReportTest {
    @TempDir
    Path folder;

    private final ModSettings settings = new ModSettings("demo");
    private final OptionGroup general = TestOptions.wrap(settings).rules("general");

    @Test
    void entryOfTheWrongTypeIsNotOutOfBounds() throws IOException {
        general.integerList("levels", List.of(), 0, 10);
        Outcome outcome = read("{\"general\": {\"levels\": [1, \"x\", 3]}}");
        assertEquals(Map.of("levels", List.of(1, 3)), values(outcome));
        assertEquals(List.of("DROPPED_LIST_ENTRY levels [1,3]"), problems(outcome));
    }

    @Test
    void wholeNumberWrittenWithAPointIsDropped() throws IOException {
        general.integerList("levels", List.of(), 0, 10);
        Outcome outcome = read("{\"general\": {\"levels\": [1, 3.0]}}");
        assertEquals(Map.of("levels", List.of(1)), values(outcome));
        assertEquals(List.of("DROPPED_LIST_ENTRY levels [1]"), problems(outcome));
    }

    @Test
    void malformedIdIsNotOutOfBounds() throws IOException {
        general.idList("blocks", IdKind.BLOCK, List.of());
        Outcome outcome = read("{\"general\": {\"blocks\": [\"stone\", \"Bad Id\"]}}");
        assertEquals(Map.of("blocks", List.of("minecraft:stone")), values(outcome));
        assertEquals(List.of("DROPPED_LIST_ENTRY blocks [\"minecraft:stone\"]"), problems(outcome));
    }

    @Test
    void duplicateListEntryIsNotOutOfBounds() throws IOException {
        general.idList("blocks", IdKind.BLOCK, List.of());
        Outcome outcome = read("{\"general\": {\"blocks\": [\"stone\", \"create:gear\", \"minecraft:stone\"]}}");
        assertEquals(Map.of("blocks", List.of("minecraft:stone", "create:gear")), values(outcome));
        assertEquals(List.of("DROPPED_LIST_ENTRY blocks [\"minecraft:stone\",\"create:gear\"]"), problems(outcome));
    }

    @Test
    void duplicateIsLeftOutByTheEntryCheck() {
        ListOption<String> blocks = ListOption.ids("blocks", IdKind.BLOCK, List.of(), 8, new Slot<>(List.of()));
        assertEquals(Optional.of(List.of("minecraft:stone")), blocks.fromJson(JsonParser.parseString("[\"stone\", \"minecraft:stone\"]")));
    }

    @Test
    void entryPastItsRangeStaysOutOfBounds() throws IOException {
        general.integerList("levels", List.of(), 0, 10);
        Outcome outcome = read("{\"general\": {\"levels\": [1, 11]}}");
        assertEquals(Map.of("levels", List.of(1)), values(outcome));
        assertEquals(List.of("OUT_OF_BOUNDS levels [1]"), problems(outcome));
    }

    private Outcome read(String json) throws IOException {
        Path file = folder.resolve("demo.json");
        Files.writeString(file, json);
        return ConfigFileReader.read(file, settings, Side.RULES);
    }

    private static Map<String, Object> values(Outcome outcome) {
        Map<String, Object> values = new LinkedHashMap<>();
        outcome.found().forEach(found -> values.put(found.setting().key(), found.value()));
        return values;
    }

    private static List<String> problems(Outcome outcome) {
        return outcome.report().problems().stream()
            .map(problem -> String.join(" ", Stream.of(problem.kind().name(), problem.key(), problem.detail())
                .filter(part -> !part.isEmpty())
                .toList()))
            .toList();
    }
}
