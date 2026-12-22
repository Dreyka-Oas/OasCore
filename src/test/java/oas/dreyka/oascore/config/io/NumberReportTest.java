package oas.dreyka.oascore.config.io;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import oas.dreyka.oascore.api.OptionGroup;
import oas.dreyka.oascore.api.TestOptions;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.io.read.ConfigFileReader.Outcome;
import oas.dreyka.oascore.config.io.read.ReadOutcomes;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static oas.dreyka.oascore.config.io.read.ReadOutcomes.problems;
import static oas.dreyka.oascore.config.io.read.ReadOutcomes.values;

/** Checks what is reported for a badly written number. */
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
        return ReadOutcomes.read(folder, settings, json);
    }
}
