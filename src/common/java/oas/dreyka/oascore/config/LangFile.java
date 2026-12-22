package oas.dreyka.oascore.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Reads a language file. One that cannot be read gives no text. */
public final class LangFile {
    private static final Logger LOGGER = LoggerFactory.getLogger("OasCore");

    private LangFile() {
    }

    public static Map<String, String> read(String languageCode) {
        try (InputStream in = LangFile.class.getResourceAsStream("/assets/oascore/lang/" + languageCode + ".json")) {
            return in == null ? Map.of() : parse(in);
        } catch (IOException e) {
            LOGGER.warn("Could not read the {} texts of OasCore", languageCode, e);
            return Map.of();
        }
    }

    public static Map<String, String> read(InputStream file) {
        try (file) {
            return parse(file);
        } catch (IOException e) {
            LOGGER.warn("Could not read a texts file of OasCore", e);
            return Map.of();
        }
    }

    private static Map<String, String> parse(InputStream in) {
        try {
            JsonElement root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            if (!root.isJsonObject()) {
                LOGGER.warn("A texts file of OasCore holds no JSON object");
                return Map.of();
            }
            return root.getAsJsonObject().entrySet().stream()
                .filter(entry -> isText(entry.getValue()))
                .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, entry -> entry.getValue().getAsString()));
        } catch (JsonParseException e) {
            LOGGER.warn("A texts file of OasCore is not valid JSON", e);
            return Map.of();
        }
    }

    private static boolean isText(JsonElement value) {
        return value.isJsonPrimitive();
    }
}
