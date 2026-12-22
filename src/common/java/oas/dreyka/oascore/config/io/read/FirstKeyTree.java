package oas.dreyka.oascore.config.io.read;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.MalformedJsonException;
import java.io.EOFException;
import java.io.IOException;
import java.io.StringReader;
import java.util.List;
import oas.dreyka.oascore.config.io.LoadReport;

/** Reads JSON keeping the first of repeated keys. The depth is limited so no file can overflow the stack. */
final class FirstKeyTree {
    static final int DEEPEST = 64;

    private FirstKeyTree() {
    }

    static JsonElement read(String text, List<LoadReport.Problem> problems) throws IOException {
        JsonReader reader = new JsonReader(new StringReader(text));
        reader.setLenient(true);
        try {
            reader.peek();
        } catch (EOFException empty) {
            return JsonNull.INSTANCE;
        }
        JsonElement root = value(reader, problems, 1);
        if (reader.peek() != JsonToken.END_DOCUMENT) {
            throw new MalformedJsonException("Did not consume the entire document");
        }
        return root;
    }

    private static JsonElement value(JsonReader reader, List<LoadReport.Problem> problems, int depth) throws IOException {
        if (reader.peek() != JsonToken.BEGIN_OBJECT) {
            return JsonParser.parseReader(reader);
        }
        if (depth > DEEPEST) {
            throw new MalformedJsonException("More than " + DEEPEST + " nested objects, " + reader);
        }
        JsonObject object = new JsonObject();
        reader.beginObject();
        while (reader.hasNext()) {
            String key = reader.nextName();
            if (object.has(key)) {
                reportDuplicate(key, problems);
                reader.skipValue();
            } else {
                object.add(key, value(reader, problems, depth + 1));
            }
        }
        reader.endObject();
        return object;
    }

    static void reportDuplicate(String key, List<LoadReport.Problem> problems) {
        LoadReport.Problem duplicate = new LoadReport.Problem(LoadReport.Kind.DUPLICATE_KEY, key, "");
        if (!problems.contains(duplicate)) {
            problems.add(duplicate);
        }
    }
}
