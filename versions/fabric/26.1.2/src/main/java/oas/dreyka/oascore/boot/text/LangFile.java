package oas.dreyka.oascore.boot.text;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public final class LangFile {
    private static final Type ENTRIES = new TypeToken<Map<String, String>>() { }.getType();

    private LangFile() {
    }

    public static Map<String, String> read(String languageCode) {
        try (InputStream in = LangFile.class.getResourceAsStream("/assets/oascore/lang/" + languageCode + ".json")) {
            if (in == null) {
                return Map.of();
            }
            Map<String, String> entries = new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), ENTRIES);
            return entries == null ? Map.of() : Map.copyOf(entries);
        } catch (IOException | JsonParseException e) {
            return Map.of();
        }
    }
}
