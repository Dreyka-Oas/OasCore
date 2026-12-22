package oas.dreyka.oascore.config.io.read;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.Setting;
import oas.dreyka.oascore.config.io.LoadReport;

/** Reads a settings file, repairs what it can and reports the rest. */
public final class ConfigFileReader {
    private ConfigFileReader() {
    }

    public static Outcome read(Path file, ModSettings settings, Side side) {
        if (!Files.exists(file)) {
            return new Outcome(Status.ABSENT, List.of(), new LoadReport(file, List.of()));
        }
        if (Files.isDirectory(file)) {
            LoadReport.Problem folder = new LoadReport.Problem(LoadReport.Kind.FOLDER_IN_PLACE, "", "");
            return new Outcome(Status.FOLDER, List.of(), new LoadReport(file, List.of(folder)));
        }
        List<LoadReport.Problem> parsing = new ArrayList<>();
        Map<String, JsonElement> values;
        try {
            JsonElement root = JsonFile.parse(file, parsing);
            if (!root.isJsonObject()) {
                return unreadable(file, "it does not hold a JSON object");
            }
            values = flatten(root.getAsJsonObject(), parsing);
        } catch (JsonFile.Unreadable e) {
            return unreadable(file, e.getMessage());
        }
        return readValues(file, new Written(values, parsing), settings, side);
    }

    private static Outcome readValues(Path file, Written read, ModSettings settings, Side side) {
        Map<String, JsonElement> values = read.values();
        List<Setting<?>> sideSettings = settings.settings(side);
        Set<String> optionKeys = sideSettings.stream().map(Setting::key).collect(Collectors.toCollection(LinkedHashSet::new));
        Set<String> exact = values.keySet().stream().filter(optionKeys::contains).collect(Collectors.toSet());
        List<String> unknown = values.keySet().stream().filter(key -> !optionKeys.contains(key)).toList();
        NameRepair.Result repair = NameRepair.resolve(unknown, optionKeys, exact, settings.formerKeys(side));
        if (exact.isEmpty() && repair.repaired().isEmpty()) {
            return unreadable(file, "no option of this mod was found in it");
        }
        Map<String, JsonElement> byOption = new LinkedHashMap<>();
        repair.repaired().forEach((written, key) -> byOption.put(key, values.get(written)));
        exact.forEach(key -> byOption.put(key, values.get(key)));
        List<LoadReport.Problem> problems = new ArrayList<>(read.parsing());
        problems.addAll(repair.problems());
        List<Found<?>> found = new ArrayList<>();
        for (Setting<?> setting : sideSettings) {
            JsonElement element = byOption.get(setting.key());
            if (element != null) {
                ValueReader.read(setting, element, problems).ifPresent(found::add);
            }
        }
        return new Outcome(Status.READ, found, new LoadReport(file, problems));
    }

    private record Written(Map<String, JsonElement> values, List<LoadReport.Problem> parsing) {
    }

    private static Map<String, JsonElement> flatten(JsonObject root, List<LoadReport.Problem> problems) {
        Map<String, JsonElement> values = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry : root.entrySet()) {
            if (entry.getValue().isJsonObject()) {
                entry.getValue().getAsJsonObject().entrySet().forEach(inner -> keepFirst(values, inner, problems));
            } else {
                keepFirst(values, entry, problems);
            }
        }
        return values;
    }

    private static void keepFirst(Map<String, JsonElement> values, Map.Entry<String, JsonElement> entry, List<LoadReport.Problem> problems) {
        if (values.putIfAbsent(entry.getKey(), entry.getValue()) != null) {
            FirstKeyTree.reportDuplicate(entry.getKey(), problems);
        }
    }

    private static Outcome unreadable(Path file, String reason) {
        LoadReport.Problem problem = new LoadReport.Problem(LoadReport.Kind.UNREADABLE, "", reason);
        return new Outcome(Status.UNREADABLE, List.of(), new LoadReport(file, List.of(problem)));
    }

    public enum Status {
        ABSENT,
        READ,
        UNREADABLE,
        FOLDER
    }

    public record Found<T>(Setting<T> setting, T value) {
        public boolean store() {
            return setting.store(value);
        }
    }

    public record Outcome(Status status, List<Found<?>> found, LoadReport report) {
        public Outcome {
            found = List.copyOf(found);
        }
    }
}
