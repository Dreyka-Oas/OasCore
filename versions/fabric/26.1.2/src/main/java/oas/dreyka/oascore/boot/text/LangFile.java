package oas.dreyka.oascore.boot.text;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.stream.Collectors;

public final class LangFile {
    private LangFile() {
    }

    public static Map<String, String> read(String languageCode) {
        try (InputStream in = LangFile.class.getResourceAsStream("/assets/oascore/lang/" + languageCode + ".json")) {
            return in == null ? Map.of() : parse(in);
        } catch (IOException e) {
            return Map.of();
        }
    }

    public static Map<String, String> read(Path file) {
        try (InputStream in = Files.newInputStream(file)) {
            return parse(in);
        } catch (IOException e) {
            return Map.of();
        }
    }

    private static Map<String, String> parse(InputStream in) {
        try {
            JsonElement root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            if (!root.isJsonObject()) {
                return Map.of();
            }
            return root.getAsJsonObject().entrySet().stream()
                .filter(entry -> isText(entry.getValue()))
                .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, entry -> entry.getValue().getAsString()));
        } catch (JsonParseException e) {
            return Map.of();
        }
    }

    private static boolean isText(JsonElement value) {
        return value.isJsonPrimitive() && value.getAsJsonPrimitive().isString();
    }
}
