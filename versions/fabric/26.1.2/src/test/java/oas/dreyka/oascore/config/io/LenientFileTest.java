package oas.dreyka.oascore.config.io;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.api.TestOptions;
import oas.dreyka.oascore.api.option.list.IdKind;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.fixture.DemoSettings;
import oas.dreyka.oascore.config.io.ConfigFileReader.Outcome;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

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
