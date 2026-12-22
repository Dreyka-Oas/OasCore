package oas.dreyka.oascore.config.io.read;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import oas.dreyka.oascore.config.fixture.settings.DemoSettings;
import oas.dreyka.oascore.config.io.read.ConfigFileReader.Outcome;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static oas.dreyka.oascore.config.io.read.ReadOutcomes.problems;
import static oas.dreyka.oascore.config.io.read.ReadOutcomes.values;

/** Checks that values out of bounds are brought back inside. */
class ConfigFileBoundsTest {
    @TempDir
    Path folder;

    private final DemoSettings demo = DemoSettings.standalone();

    @Test
    void aTextLongerThanItsLimitIsCutToTheLimit() throws IOException {
        Outcome outcome = read("{\"limits\": {\"nameTag\": \"\uD834\uDD1Eabcdefghijklmnopqrst\"}}");
        assertEquals(Map.of("nameTag", "\uD834\uDD1Eabcdefghijklmno"), values(outcome));
        assertEquals(List.of("OUT_OF_BOUNDS nameTag \uD834\uDD1Eabcdefghijklmno"), problems(outcome));
    }

    @Test
    void aDecimalAboveItsMaximumIsBroughtBackToIt() throws IOException {
        Outcome outcome = read("{\"general\": {\"wakeChance\": 1.5}}");
        assertEquals(Map.of("wakeChance", 1.0), values(outcome));
        assertEquals(List.of("OUT_OF_BOUNDS wakeChance 1"), problems(outcome));
    }

    @Test
    void aDecimalBelowItsMinimumIsBroughtBackToIt() throws IOException {
        Outcome outcome = read("{\"general\": {\"wakeChance\": -0.25}}");
        assertEquals(Map.of("wakeChance", 0.0), values(outcome));
        assertEquals(List.of("OUT_OF_BOUNDS wakeChance 0"), problems(outcome));
    }

    private Outcome read(String json) throws IOException {
        return ReadOutcomes.read(folder, demo.settings, json);
    }
}
