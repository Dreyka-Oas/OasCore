package oas.dreyka.oascore.config.flags;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.UnaryOperator;
import java.util.regex.Pattern;

/** A map of flag lines as JSON: one array of words per id or group. */
public final class FlagMaps<E extends Enum<E>> {
    private static final Pattern KEY = Pattern.compile("[a-z0-9_.-]{1,64}(:[a-z0-9_./-]{1,192})?");
    private static final int AROUND_A_LINE = "\"\":,".length();

    private final FlagWords<E> words;

    public FlagMaps(FlagWords<E> words) {
        this.words = words;
    }

    public JsonElement toJson(Map<String, Set<E>> value) {
        JsonObject json = new JsonObject();
        value.forEach((key, flags) -> {
            JsonArray array = new JsonArray();
            words.written(flags).forEach(array::add);
            json.add(key, array);
        });
        return json;
    }

    /** A line that cannot be read is left out whole: half of its flags would let in what its author blocked. */
    public Optional<Map<String, Set<E>>> fromJson(JsonElement element, UnaryOperator<String> fullKey) {
        if (!element.isJsonObject()) {
            return Optional.empty();
        }
        Map<String, Set<E>> read = new TreeMap<>();
        element.getAsJsonObject().entrySet().forEach(entry -> {
            String key = fullKey.apply(entry.getKey().strip().toLowerCase(Locale.ROOT));
            if (KEY.matcher(key).matches()) {
                texts(entry.getValue()).flatMap(words::flags).ifPresent(flags -> read.putIfAbsent(key, flags));
            }
        });
        return Optional.of(Collections.unmodifiableMap(read));
    }

    /** The map with that line set from its text, without it for "inherited"; empty when a flag is unknown. */
    public Optional<Map<String, Set<E>>> withLine(Map<String, Set<E>> value, String line, String text) {
        Map<String, Set<E>> changed = new TreeMap<>(value);
        if (text.equals(FlagWords.INHERITED)) {
            changed.remove(line);
            return Optional.of(Collections.unmodifiableMap(changed));
        }
        Optional<Set<E>> flags = words.flags(text.equals(FlagWords.NONE) ? List.of() : List.of(text.split(",")));
        flags.ifPresent(found -> changed.put(line, found));
        return flags.map(found -> Collections.unmodifiableMap(changed));
    }

    /** The first lines whose text fits in that many letters. */
    public JsonObject firstLines(Map<String, Set<E>> value, int longest) {
        JsonObject kept = new JsonObject();
        int length = "{}".length();
        for (Map.Entry<String, JsonElement> entry : toJson(value).getAsJsonObject().entrySet()) {
            length += entry.getKey().length() + entry.getValue().toString().length() + AROUND_A_LINE;
            if (length <= longest) {
                kept.add(entry.getKey(), entry.getValue());
            }
        }
        return kept;
    }

    private static Optional<List<String>> texts(JsonElement element) {
        if (!element.isJsonArray()) {
            return Optional.empty();
        }
        List<String> texts = new ArrayList<>();
        for (JsonElement item : element.getAsJsonArray()) {
            if (!item.isJsonPrimitive()) {
                return Optional.empty();
            }
            texts.add(item.getAsString());
        }
        return Optional.of(texts);
    }
}
