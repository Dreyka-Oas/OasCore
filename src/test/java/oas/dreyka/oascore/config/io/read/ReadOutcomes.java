package oas.dreyka.oascore.config.io.read;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.io.read.ConfigFileReader.Outcome;

/** Reads a settings file for a test and sums up the result. */
public final class ReadOutcomes {
    private ReadOutcomes() {
    }

    public static Outcome read(Path folder, ModSettings settings, String json) throws IOException {
        Path file = folder.resolve("demo.json");
        Files.writeString(file, json);
        return ConfigFileReader.read(file, settings, Side.RULES);
    }

    public static Map<String, Object> values(Outcome outcome) {
        Map<String, Object> values = new LinkedHashMap<>();
        outcome.found().forEach(found -> values.put(found.setting().key(), found.value()));
        return values;
    }

    public static List<String> problems(Outcome outcome) {
        return outcome.report().problems().stream()
            .map(problem -> String.join(" ", Stream.of(problem.kind().name(), problem.key(), problem.detail())
                .filter(part -> !part.isEmpty())
                .toList()))
            .toList();
    }
}
