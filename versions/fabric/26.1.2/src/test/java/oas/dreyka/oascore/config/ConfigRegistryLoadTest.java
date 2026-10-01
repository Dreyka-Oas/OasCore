package oas.dreyka.oascore.config;

import oas.dreyka.oascore.config.fixture.DemoSettings;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
import java.util.List;
import java.util.Map;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.api.TestOptions;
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

    @Test
    void aBackupWhoseOldCopiesCannotBeRemovedStillCountsAsMoved() throws IOException {
        Path backups = Files.createDirectories(oasRoot.resolve("demo/backup"));
        Files.createDirectories(backups.resolve("demo-20200101-000000-000.json/stuck"));
        for (int day = 2; day <= 5; day++) {
            Files.writeString(backups.resolve("demo-2020010" + day + "-000000-000.json"), "{}");
        }
        Files.writeString(oasRoot.resolve("demo/demo.json"), "{ broken");
        registry.register("demo");
        assertEquals("{ broken", Files.readString(backups.resolve("demo-20260928-100000-000.json")));
        assertEquals(List.of(LoadReport.Kind.UNREADABLE, LoadReport.Kind.MOVED_TO_BACKUP),
            registry.lastRulesReport("demo").orElseThrow().problems().stream().map(LoadReport.Problem::kind).toList());
        assertTrue(Files.readString(oasRoot.resolve("demo/demo.json")).contains("\"sleepDistance\": 48"));
    }

    @Test
    void aSettingDeclaredAfterRegisterIsRefusedBeforeTheFileIsTouched() throws IOException {
        registry.register("demo");
        byte[] registered = Files.readAllBytes(oasRoot.resolve("demo/demo.json"));
        IllegalStateException refused = assertThrows(IllegalStateException.class,
            () -> TestOptions.wrap(demo.settings).rules("late").integer("lateCount", 3));
        assertEquals("demo declares lateCount after register: declare every setting before register", refused.getMessage());
        assertFalse(demo.settings.find("lateCount").isPresent());
        assertArrayEquals(registered, Files.readAllBytes(oasRoot.resolve("demo/demo.json")));
    }
}
