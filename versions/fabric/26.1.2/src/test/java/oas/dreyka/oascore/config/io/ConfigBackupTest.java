package oas.dreyka.oascore.config.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigBackupTest {
    private static final Instant START = Instant.parse("2026-09-28T10:00:00Z");

    @TempDir
    Path folder;

    @Test
    void theFiveNewestBackupsOfAFileAreKept() throws IOException {
        Path backups = folder.resolve("backup");
        Files.writeString(folder.resolve("demo-client.json"), "{}");
        Path clientBackup = ConfigBackup.moveAside(folder.resolve("demo-client.json"), backups, at(0));
        List<Path> moved = new ArrayList<>();
        for (int second = 0; second < 7; second++) {
            Files.writeString(folder.resolve("demo.json"), "{\"n\": " + second + "}");
            moved.add(ConfigBackup.moveAside(folder.resolve("demo.json"), backups, at(second)));
        }
        try (Stream<Path> files = Files.list(backups)) {
            List<Path> left = files.filter(file -> file.getFileName().toString().startsWith("demo-2")).sorted().toList();
            assertEquals(moved.subList(2, 7), left);
        }
        assertEquals("demo-20260928-100006-000.json", moved.get(6).getFileName().toString());
        assertTrue(Files.exists(clientBackup));
    }

    @Test
    void twoBackupsAtTheSameInstantBothSurvive() throws IOException {
        Path backups = folder.resolve("backup");
        Files.writeString(folder.resolve("demo.json"), "{\"n\": 1}");
        Path first = ConfigBackup.moveAside(folder.resolve("demo.json"), backups, at(0));
        Files.writeString(folder.resolve("demo.json"), "{\"n\": 2}");
        Path second = ConfigBackup.moveAside(folder.resolve("demo.json"), backups, at(0));
        assertEquals("{\"n\": 1}", Files.readString(first));
        assertEquals("{\"n\": 2}", Files.readString(second));
    }

    private static Clock at(int second) {
        return Clock.fixed(START.plusSeconds(second), ZoneOffset.UTC);
    }
}
