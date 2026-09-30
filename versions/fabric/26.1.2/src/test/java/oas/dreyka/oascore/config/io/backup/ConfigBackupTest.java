package oas.dreyka.oascore.config.io.backup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import oas.dreyka.oascore.config.storage.LogLines;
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

    @Test
    void aListingThatFailsAfterTheMoveStillLeavesTheFileInBackup() throws IOException {
        Files.writeString(folder.resolve("demo.json"), "{ broken");
        Path moved = ConfigBackup.moveAside(folder.resolve("demo.json"), folder.resolve("backup"), at(0),
            directory -> Stream.generate(() -> {
                throw new UncheckedIOException(new IOException("the disk went away"));
            }));
        assertEquals("{ broken", Files.readString(moved));
    }

    @Test
    void anEntryThatCannotBeDeletedDoesNotStopTheTrim() throws IOException {
        Path backups = Files.createDirectories(folder.resolve("backup"));
        List<Path> made = new ArrayList<>();
        for (int second = 0; second < 7; second++) {
            Path backup = backups.resolve("demo-20260928-10000" + second + "-000.json");
            if (second == 2) {
                Files.createFile(Files.createDirectory(backup).resolve("stuck"));
            } else {
                Files.writeString(backup, "{}");
            }
            Files.setLastModifiedTime(backup, FileTime.from(START.plusSeconds(second)));
            made.add(backup);
        }
        Files.writeString(folder.resolve("demo.json"), "{}");
        made.add(ConfigBackup.moveAside(folder.resolve("demo.json"), backups, at(7)));
        try (Stream<Path> files = Files.list(backups)) {
            assertEquals(made.subList(2, 8), files.sorted().toList());
        }
    }

    @Test
    void copiesMadeInTheSameMillisecondKeepTheOrderTheyWereMadeIn() throws IOException {
        Path backups = folder.resolve("backup");
        List<Path> moved = new ArrayList<>();
        for (int copy = 0; copy < 7; copy++) {
            Files.writeString(folder.resolve("demo.json"), "{\"n\": " + copy + "}");
            moved.add(ConfigBackup.moveAside(folder.resolve("demo.json"), backups, at(0)));
        }
        try (Stream<Path> files = Files.list(backups)) {
            assertEquals(Set.copyOf(moved.subList(2, 7)), files.collect(Collectors.toSet()));
        }
    }

    @Test
    void aBackupWhoseTimeCannotBeSetIsStillTheNewestAtTheNextTrim() throws IOException {
        Path backups = folder.resolve("backup");
        Path file = folder.resolve("demo.json");
        List<Path> made = new ArrayList<>();
        for (int second = 0; second < 5; second++) {
            Files.writeString(file, "{\"n\": " + second + "}");
            made.add(ConfigBackup.moveAside(file, backups, at(second)));
        }
        Files.writeString(file, "{\"n\": 5}");
        Files.setLastModifiedTime(file, FileTime.from(Instant.parse("2020-01-01T00:00:00Z")));
        try (LogLines log = new LogLines()) {
            made.add(ConfigBackup.moveAside(file, backups, at(5), new NoTime()));
            assertEquals(List.of("OasCore could not set the time of demo-20260928-100005-000.json, the trim orders it by its name"),
                log.startingWith("OasCore could not"));
        }
        Files.writeString(file, "{\"n\": 6}");
        made.add(ConfigBackup.moveAside(file, backups, at(6)));
        try (Stream<Path> files = Files.list(backups)) {
            assertEquals(made.subList(2, 7), files.sorted().toList());
        }
    }

    private static Clock at(int second) {
        return Clock.fixed(START.plusSeconds(second), ZoneOffset.UTC);
    }

    private static final class NoTime implements BackupTrim.Disk {
        @Override
        public Stream<Path> list(Path directory) throws IOException {
            return Files.list(directory);
        }

        @Override
        public void setTime(Path file, FileTime time) throws IOException {
            throw new IOException("this disk keeps its own times");
        }
    }
}
