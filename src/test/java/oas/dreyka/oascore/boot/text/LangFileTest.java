package oas.dreyka.oascore.boot.text;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import oas.dreyka.oascore.config.LangFile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LangFileTest {
    @TempDir
    Path folder;

    @Test
    void aNullValueIsDropped() throws IOException {
        Path file = folder.resolve("en_us.json");
        Files.writeString(file, "{\"a\": \"x\", \"b\": null}");
        assertEquals(Map.of("a", "x"), LangFile.read(Files.newInputStream(file)));
    }

    @Test
    void aDuplicateKeyKeepsTheLastValue() throws IOException {
        assertEquals(Map.of("a", "c"), read("{\"a\":\"b\",\"a\":\"c\"}"));
    }

    @Test
    void aNestedObjectIsSkippedAndTheRestKept() throws IOException {
        assertEquals(Map.of("b", "t"), read("{\"a\":{\"x\":1},\"b\":\"t\"}"));
    }

    @Test
    void anArrayIsSkippedAndTheRestKept() throws IOException {
        assertEquals(Map.of("b", "t"), read("{\"a\":[\"x\"],\"b\":\"t\"}"));
    }

    @Test
    void numbersAndBooleansAreKeptAsTheirText() throws IOException {
        assertEquals(Map.of("a", "5", "b", "true", "e", "t"),
            read("{\"a\": 5, \"b\": true, \"c\": {\"x\": 1}, \"d\": [\"x\"], \"e\": \"t\"}"));
    }

    @Test
    void aFileStartingWithAByteOrderMarkIsReadWhole() throws IOException {
        assertEquals(Map.of("a", "x", "b", "y"), read("\uFEFF{\"a\": \"x\", \"b\": \"y\"}"));
    }

    @Test
    void escapesComeOutAsTheCharacterAndTheLineBreak() throws IOException {
        assertEquals(Map.of("e", "caf\u00e9", "n", "one\ntwo"), read("{\"e\": \"caf\\u00e9\", \"n\": \"one\\ntwo\"}"));
    }

    private Map<String, String> read(String json) throws IOException {
        Path file = folder.resolve("en_us.json");
        Files.writeString(file, json);
        return LangFile.read(Files.newInputStream(file));
    }
}
