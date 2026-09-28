package oas.dreyka.oascore.boot.text;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Objects;

public final class LangFile {
    private static final Type ENTRIES = new TypeToken<Map<String, String>>() { }.getType();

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
            Map<String, String> entries = new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), ENTRIES);
            if (entries == null) {
                return Map.of();
            }
            entries.values().removeIf(Objects::isNull);
            return Map.copyOf(entries);
        } catch (JsonParseException e) {
            return Map.of();
        }
    }
}
