package oas.dreyka.oascore.config.io.read;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.fixture.settings.DemoSettings;
import oas.dreyka.oascore.config.fixture.RawBytes;
import oas.dreyka.oascore.config.io.read.ConfigFileReader.Outcome;
import oas.dreyka.oascore.config.io.read.ConfigFileReader.Status;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static oas.dreyka.oascore.config.io.read.ReadOutcomes.problems;
import static oas.dreyka.oascore.config.io.read.ReadOutcomes.values;

/** Checks files that are not saved as UTF-8. */
class ConfigFileEncodingTest {
    @TempDir
    Path folder;

    private final DemoSettings demo = DemoSettings.standalone();

    @Test
    void aLatinOneByteInATextValueKeepsTheRestOfTheFile() throws IOException {
        byte[] content = RawBytes.around("{\"limits\": {\"nameTag\": \"Caf", 0xE9, "\"}, \"general\": {\"enabled\": false}}");
        Path file = folder.resolve("demo.json");
        Files.write(file, content);
        Outcome outcome = ConfigFileReader.read(file, demo.settings, Side.RULES);
        assertEquals(Status.READ, outcome.status());
        assertEquals(false, values(outcome).get("enabled"));
    }

    @Test
    void utf16FileIsReadInPlace() throws IOException {
        Outcome outcome = readWithMark(new byte[] {(byte) 0xFF, (byte) 0xFE}, StandardCharsets.UTF_16LE);
        assertEquals(Map.of("sleepDistance", 100, "nameTag", "Café"), values(outcome));
        assertEquals(List.of("READ_AS_UTF_16"), problems(outcome));
    }

    @Test
    void utf16BigEndianFileIsReadInPlace() throws IOException {
        Outcome outcome = readWithMark(new byte[] {(byte) 0xFE, (byte) 0xFF}, StandardCharsets.UTF_16BE);
        assertEquals(Map.of("sleepDistance", 100, "nameTag", "Café"), values(outcome));
        assertEquals(List.of("READ_AS_UTF_16"), problems(outcome));
    }

    private Outcome readWithMark(byte[] mark, Charset charset) throws IOException {
        byte[] text = "{\"general\": {\"sleepDistance\": 100}, \"nameTag\": \"Café\"}".getBytes(charset);
        byte[] content = RawBytes.joined(mark, text);
        Path file = folder.resolve("demo.json");
        Files.write(file, content);
        return ConfigFileReader.read(file, demo.settings, Side.RULES);
    }
}
