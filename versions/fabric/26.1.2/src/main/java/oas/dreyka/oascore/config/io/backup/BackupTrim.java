package oas.dreyka.oascore.config.io.backup;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

final class BackupTrim {
    static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");
    private static final Logger LOGGER = LoggerFactory.getLogger("OasCore");
    private static final int KEPT = 5;
    private static final Comparator<Made> NEWEST_FIRST = Comparator.comparing(Made::at)
        .thenComparing(Made::stamp)
        .thenComparingInt(Made::copy)
        .thenComparing(Made::name)
        .reversed();

    private BackupTrim() {
    }

    static Pattern ownNames(String stem) {
        return Pattern.compile(Pattern.quote(stem) + "-(\\d{8}-\\d{6}-\\d{3})(?:-(\\d{1,9}))?\\.json");
    }

    static void trim(Path backupDirectory, String stem, Path made, Clock clock, Disk disk) {
        Pattern own = ownNames(stem);
        ZoneId zone = clock.getZone();
        List<Made> backups = new ArrayList<>();
        try (Stream<Path> files = disk.list(backupDirectory)) {
            files.filter(file -> !file.equals(made))
                .forEach(file -> Made.of(file, own, zone, lastModified(file)).ifPresent(backups::add));
        } catch (IOException | UncheckedIOException e) {
            LOGGER.warn("OasCore could not remove the old backups of {} in {}", stem, backupDirectory, e);
            return;
        }
        Made newest = Made.of(made, own, zone, clock.instant()).orElseThrow().after(backups);
        try {
            disk.setTime(newest.path(), FileTime.from(newest.at()));
        } catch (IOException e) {
            LOGGER.warn("OasCore could not set the time of {}, the trim orders it by its name", newest.name(), e);
        }
        backups.add(newest);
        backups.sort(NEWEST_FIRST);
        List<IOException> failures = new ArrayList<>();
        for (Made old : backups.subList(Math.min(KEPT, backups.size()), backups.size())) {
            try {
                Files.deleteIfExists(old.path());
            } catch (IOException e) {
                failures.add(e);
            }
        }
        if (!failures.isEmpty()) {
            LOGGER.warn("OasCore could not remove the old backups of {} in {}", stem, backupDirectory, failures.getFirst());
        }
    }

    private static Instant lastModified(Path file) {
        try {
            return Files.getLastModifiedTime(file).toInstant();
        } catch (IOException e) {
            return Instant.MIN;
        }
    }

    interface Disk {
        Stream<Path> list(Path directory) throws IOException;

        default void setTime(Path file, FileTime time) throws IOException {
            Files.setLastModifiedTime(file, time);
        }
    }

    private record Made(Path path, Instant at, String stamp, int copy) {
        static Optional<Made> of(Path path, Pattern own, ZoneId zone, Instant modified) {
            Matcher name = own.matcher(path.getFileName().toString());
            if (!name.matches()) {
                return Optional.empty();
            }
            Instant named = named(name.group(1), zone);
            int copy = name.group(2) == null ? 1 : Integer.parseInt(name.group(2));
            return Optional.of(new Made(path, modified.isAfter(named) ? modified : named, name.group(1), copy));
        }

        private static Instant named(String stamp, ZoneId zone) {
            try {
                return LocalDateTime.parse(stamp, STAMP).atZone(zone).toInstant();
            } catch (DateTimeParseException e) {
                return Instant.MIN;
            }
        }

        String name() {
            return path.getFileName().toString();
        }

        Made after(List<Made> earlier) {
            Instant last = earlier.stream().map(Made::at).max(Comparator.naturalOrder()).orElse(Instant.MIN);
            return last.isBefore(at) ? this : new Made(path, last.plusMillis(1), stamp, copy);
        }
    }
}
