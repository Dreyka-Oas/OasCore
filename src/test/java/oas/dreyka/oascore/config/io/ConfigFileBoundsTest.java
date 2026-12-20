package oas.dreyka.oascore.config.io;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.fixture.DemoSettings;
import oas.dreyka.oascore.config.io.ConfigFileReader.Outcome;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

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
        Path file = folder.resolve("demo.json");
        Files.writeString(file, json);
        return ConfigFileReader.read(file, demo.settings, Side.RULES);
    }

    private static Map<String, Object> values(Outcome outcome) {
        return outcome.found().stream()
            .collect(Collectors.toMap(found -> found.setting().key(), ConfigFileReader.Found::value));
    }

    private static List<String> problems(Outcome outcome) {
        return outcome.report().problems().stream()
            .map(problem -> problem.kind().name() + " " + problem.key() + " " + problem.detail())
            .toList();
    }
}
