package oas.dreyka.oascore.config.io;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import oas.dreyka.oascore.api.OptionGroup;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.api.TestOptions;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.io.ConfigFileReader.Outcome;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class NumberReportTest {
    @TempDir
    Path folder;

    private final ModSettings settings = new ModSettings("demo");
    private final OptionGroup general = TestOptions.wrap(settings).rules("general");

    @Test
    void aWholeNumberWrittenWithADecimalPointIsReportedAsTheWrongType() throws IOException {
        general.integer("sleepDistance", 48, 8, 256);
        Outcome outcome = read("{\"general\": {\"sleepDistance\": 64.0}}");
        assertEquals(Map.of(), values(outcome));
        assertEquals(List.of("WRONG_TYPE sleepDistance a whole number"), problems(outcome));
    }

    @Test
    void aDecimalUnderItsOnlyBoundIsReportedOutOfBounds() throws IOException {
        general.decimal("radius", 4, 0, Double.POSITIVE_INFINITY);
        Outcome outcome = read("{\"general\": {\"radius\": -3}}");
        assertEquals(Map.of("radius", 0.0), values(outcome));
        assertEquals(List.of("OUT_OF_BOUNDS radius 0"), problems(outcome));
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
