package oas.dreyka.oascore.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.io.LoadReport;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigRegistryLoadTest {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-09-28T10:00:00Z"), ZoneOffset.UTC);
    private static final ModTexts TEXTS = new ModTexts() {
        @Override
        public String name(String modId) {
            return "Demo";
        }

        @Override
        public Map<String, String> lang(String modId, String languageCode) {
            return Map.of();
        }
    };

    @TempDir
    Path oasRoot;

    private ConfigRegistry registry;
    private DemoSettings demo;

    @BeforeEach
    void defineDemo() {
        registry = new ConfigRegistry(oasRoot, true, CLOCK, TEXTS);
        demo = new DemoSettings(registry.define("demo"));
    }

    @AfterEach
    void closeRegistry() throws IOException {
        registry.close();
    }

    @Test
    void aFileWithANonUtf8ByteIsStillSavedAfterAnEdit() throws IOException {
        Files.createDirectories(oasRoot.resolve("demo"));
        ByteArrayOutputStream raw = new ByteArrayOutputStream();
        raw.write("{\"general\": {\"sleepDistance\": 48}, \"limits\": {\"nameTag\": \"Sleep".getBytes(StandardCharsets.US_ASCII));
        raw.write(0xE9);
        raw.write("y\"}}".getBytes(StandardCharsets.US_ASCII));
        Files.write(oasRoot.resolve("demo/demo.json"), raw.toByteArray());
        registry.register("demo");
        assertTrue(registry.edit("demo", "sleepDistance", "64", Side.RULES).isAccepted());
        assertEquals(64, demo.sleepDistance.get());
        String saved = new String(Files.readAllBytes(oasRoot.resolve("demo/demo.json")), StandardCharsets.UTF_8);
        assertTrue(saved.contains("\"sleepDistance\": 64"));
    }

    @Test
    void aFileSavedAsWindows1252KeepsItsAccents() throws IOException {
        Files.createDirectories(oasRoot.resolve("demo"));
        ByteArrayOutputStream raw = new ByteArrayOutputStream();
        raw.write("{\"limits\": {\"nameTag\": \"caf".getBytes(StandardCharsets.US_ASCII));
        raw.write(0xE9);
        raw.write("\"}}".getBytes(StandardCharsets.US_ASCII));
        Files.write(oasRoot.resolve("demo/demo.json"), raw.toByteArray());
        registry.register("demo");
        assertEquals("caf\u00e9", demo.nameTag.get());
        String saved = StandardCharsets.UTF_8.newDecoder()
            .decode(ByteBuffer.wrap(Files.readAllBytes(oasRoot.resolve("demo/demo.json")))).toString();
        assertTrue(saved.contains("\"nameTag\": \"caf\u00e9\""));
        assertEquals(LoadReport.Kind.READ_AS_WINDOWS_1252, registry.lastRulesReport("demo").orElseThrow().problems().getFirst().kind());
    }

    @Test
    void aBackupFailureKeepsTheBrokenFileAndTheDefaults() throws IOException {
        Files.createDirectories(oasRoot.resolve("demo"));
        Files.writeString(oasRoot.resolve("demo/demo.json"), "{ broken");
        Files.writeString(oasRoot.resolve("demo/backup"), "not a folder");
        registry.register("demo");
        assertEquals(48, demo.sleepDistance.get());
        assertEquals("{ broken", Files.readString(oasRoot.resolve("demo/demo.json")));
    }
}
