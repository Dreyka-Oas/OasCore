package oas.dreyka.oascore.config.io.backup;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Checks that the newest backup is kept even when its file time is lost. */
class BackupOrderTest {
    private static final Instant START = Instant.parse("2026-09-28T10:00:00Z");

    @TempDir
    Path folder;

    @Test
    void newestBackupSurvivesWhenItsTimeIsLost() throws IOException {
        Path backups = folder.resolve("backup");
        List<Path> made = new ArrayList<>();
        for (int second = 5; second < 10; second++) {
            made.add(backUp(second, backups, second));
        }
        Path afterClockWentBack = backUp(10, backups, 0);
        Files.setLastModifiedTime(afterClockWentBack, FileTime.from(Instant.parse("2020-01-01T00:00:00Z")));
        made.add(afterClockWentBack);
        Path sameTick = backUp(11, backups, 0);
        made.add(sameTick);
        try (Stream<Path> files = Files.list(backups)) {
            assertEquals(Set.copyOf(made.subList(2, 7)), files.collect(Collectors.toSet()));
        }
        assertEquals("{\"n\": 10}", Files.readString(afterClockWentBack));
        assertEquals("{\"n\": 11}", Files.readString(sameTick));
    }

    private Path backUp(int content, Path backups, int second) throws IOException {
        Path file = folder.resolve("demo.json");
        Files.writeString(file, "{\"n\": " + content + "}");
        return ConfigBackup.moveAside(file, backups, Clock.fixed(START.plusSeconds(second), ZoneOffset.UTC));
    }
}
