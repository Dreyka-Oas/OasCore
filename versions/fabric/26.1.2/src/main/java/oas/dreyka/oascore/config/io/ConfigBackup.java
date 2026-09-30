package oas.dreyka.oascore.config.io;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ConfigBackup {
    private static final Logger LOGGER = LoggerFactory.getLogger("OasCore");
    public static final int KEPT = 5;
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");

    private ConfigBackup() {
    }

    public static Path moveAside(Path file, Path backupDirectory, Clock clock) throws IOException {
        return moveAside(file, backupDirectory, clock, Files::list);
    }

    static Path moveAside(Path file, Path backupDirectory, Clock clock, Listing listing) throws IOException {
        Path target = newTarget(file, backupDirectory, clock);
        Files.move(file, target);
        trim(backupDirectory, stem(file), new Made(target, clock.instant()), listing);
        return target;
    }

    public static Optional<Path> copyAside(Path file, Path backupDirectory, Clock clock) throws IOException {
        if (Files.isDirectory(backupDirectory) && holdsCopyOf(file, backupDirectory)) {
            return Optional.empty();
        }
        Path target = newTarget(file, backupDirectory, clock);
        Files.copy(file, target);
        trim(backupDirectory, stem(file), new Made(target, clock.instant()), Files::list);
        return Optional.of(target);
    }

    private static boolean holdsCopyOf(Path file, Path backupDirectory) throws IOException {
        Pattern own = ownNames(stem(file));
        try (Stream<Path> files = Files.list(backupDirectory)) {
            for (Path backup : (Iterable<Path>) files::iterator) {
                if (own.matcher(backup.getFileName().toString()).matches() && Files.isRegularFile(backup)
                        && Files.mismatch(file, backup) == -1) {
                    return true;
                }
            }
        }
        return false;
    }

    private static Path newTarget(Path file, Path backupDirectory, Clock clock) throws IOException {
        Files.createDirectories(backupDirectory);
        return freeTarget(backupDirectory, stem(file) + "-" + LocalDateTime.now(clock).format(STAMP));
    }

    private static String stem(Path file) {
        String name = file.getFileName().toString();
        return name.endsWith(".json") ? name.substring(0, name.length() - ".json".length()) : name;
    }

    private static Pattern ownNames(String stem) {
        return Pattern.compile(Pattern.quote(stem) + "-\\d{8}-\\d{6}-\\d{3}(-\\d+)?\\.json");
    }

    private static Path freeTarget(Path backupDirectory, String stamp) {
        Path candidate = backupDirectory.resolve(stamp + ".json");
        for (int suffix = 2; Files.exists(candidate); suffix++) {
            candidate = backupDirectory.resolve(stamp + "-" + suffix + ".json");
        }
        return candidate;
    }

    private static void trim(Path backupDirectory, String stem, Made latest, Listing listing) {
        Pattern own = ownNames(stem);
        List<Made> backups = new ArrayList<>();
        try (Stream<Path> files = listing.list(backupDirectory)) {
            files.filter(file -> !file.equals(latest.path()) && own.matcher(file.getFileName().toString()).matches())
                .forEach(file -> backups.add(Made.readFrom(file)));
        } catch (IOException | UncheckedIOException e) {
            LOGGER.warn("OasCore could not remove the old backups of {} in {}", stem, backupDirectory, e);
            return;
        }
        Made newest = latest.after(backups);
        List<IOException> failures = new ArrayList<>();
        try {
            Files.setLastModifiedTime(newest.path(), FileTime.from(newest.at()));
        } catch (IOException e) {
            failures.add(e);
        }
        backups.add(newest);
        backups.sort(Comparator.comparing(Made::at).reversed());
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

    interface Listing {
        Stream<Path> list(Path directory) throws IOException;
    }

    private record Made(Path path, Instant at) {
        static Made readFrom(Path path) {
            try {
                return new Made(path, Files.getLastModifiedTime(path).toInstant());
            } catch (IOException e) {
                return new Made(path, Instant.MIN);
            }
        }

        Made after(List<Made> earlier) {
            Instant last = earlier.stream().map(Made::at).max(Comparator.naturalOrder()).orElse(Instant.MIN);
            return last.isBefore(at) ? this : new Made(path, last.plusMillis(1));
        }
    }
}
