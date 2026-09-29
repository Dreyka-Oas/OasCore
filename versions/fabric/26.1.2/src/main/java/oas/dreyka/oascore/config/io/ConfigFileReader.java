package oas.dreyka.oascore.config.io;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.api.option.BoolOption;
import oas.dreyka.oascore.api.option.ChoiceOption;
import oas.dreyka.oascore.api.option.DoubleOption;
import oas.dreyka.oascore.api.option.IntOption;
import oas.dreyka.oascore.api.option.Option;
import oas.dreyka.oascore.api.option.TextOption;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.Setting;

public final class ConfigFileReader {
    private static final Charset WINDOWS_1252 = Charset.forName("windows-1252");

    private ConfigFileReader() {
    }

    public static Outcome read(Path file, ModSettings settings, Side side) {
        if (!Files.exists(file)) {
            return new Outcome(Status.ABSENT, List.of(), new LoadReport(file, List.of()));
        }
        List<LoadReport.Problem> decoding = new ArrayList<>();
        Map<String, JsonElement> values;
        try {
            JsonElement root = JsonParser.parseString(decode(Files.readAllBytes(file), decoding));
            if (!root.isJsonObject()) {
                return unreadable(file, "it does not hold a JSON object");
            }
            values = flatten(root.getAsJsonObject());
        } catch (IOException | JsonParseException e) {
            return unreadable(file, String.valueOf(e.getMessage()));
        }
        return readValues(file, values, settings, side, decoding);
    }

    private static String decode(byte[] bytes, List<LoadReport.Problem> decoding) {
        try {
            return StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException e) {
            decoding.add(new LoadReport.Problem(LoadReport.Kind.READ_AS_WINDOWS_1252, "", ""));
            return new String(bytes, WINDOWS_1252);
        }
    }

    private static Outcome readValues(Path file, Map<String, JsonElement> values, ModSettings settings, Side side,
            List<LoadReport.Problem> decoding) {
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
        List<LoadReport.Problem> problems = new ArrayList<>(decoding);
        problems.addAll(repair.problems());
        List<Found<?>> found = new ArrayList<>();
        for (Setting<?> setting : sideSettings) {
            JsonElement element = byOption.get(setting.key());
            if (element != null) {
                readValue(setting, element, problems).ifPresent(found::add);
            }
        }
        return new Outcome(Status.READ, found, new LoadReport(file, problems));
    }

    private static <T> Optional<Found<?>> readValue(Setting<T> setting, JsonElement element, List<LoadReport.Problem> problems) {
        Option<T> option = setting.option();
        Optional<T> value = option.fromJson(element);
        if (value.isEmpty()) {
            problems.add(new LoadReport.Problem(LoadReport.Kind.WRONG_TYPE, option.key(), expected(option)));
            return Optional.empty();
        }
        T kept = value.get();
        if (option.check(kept).isPresent()) {
            kept = option.clamp(kept);
            problems.add(new LoadReport.Problem(LoadReport.Kind.OUT_OF_BOUNDS, option.key(), option.format(kept)));
        }
        return Optional.of(new Found<>(setting, kept));
    }

    private static String expected(Option<?> option) {
        return switch (option) {
            case BoolOption _ -> "true or false";
            case IntOption _ -> "a whole number";
            case DoubleOption _ -> "a number";
            case TextOption _ -> "a text";
            case ChoiceOption<?> choice -> "one of " + String.join(", ", choice.names());
        };
    }

    private static Map<String, JsonElement> flatten(JsonObject root) {
        Map<String, JsonElement> values = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry : root.entrySet()) {
            if (entry.getValue().isJsonObject()) {
                entry.getValue().getAsJsonObject().entrySet().forEach(inner -> values.put(inner.getKey(), inner.getValue()));
            } else {
                values.put(entry.getKey(), entry.getValue());
            }
        }
        return values;
    }

    private static Outcome unreadable(Path file, String reason) {
        LoadReport.Problem problem = new LoadReport.Problem(LoadReport.Kind.UNREADABLE, "", reason);
        return new Outcome(Status.UNREADABLE, List.of(), new LoadReport(file, List.of(problem)));
    }

    public enum Status {
        ABSENT,
        READ,
        UNREADABLE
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
