package oas.dreyka.oascore.config.io.backup;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public final class ConfigBackup {
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");

    private ConfigBackup() {
    }

    public static Path moveAside(Path file, Path backupDirectory, Clock clock) throws IOException {
        return moveAside(file, backupDirectory, clock, Files::list);
    }

    static Path moveAside(Path file, Path backupDirectory, Clock clock, BackupTrim.Listing listing) throws IOException {
        Path target = newTarget(file, backupDirectory, clock);
        Files.move(file, target);
        BackupTrim.trim(backupDirectory, stem(file), target, clock.instant(), listing);
        return target;
    }

    public static Optional<Path> copyAside(Path file, Path backupDirectory, Clock clock) throws IOException {
        if (Files.isDirectory(backupDirectory) && holdsCopyOf(file, backupDirectory)) {
            return Optional.empty();
        }
        Path target = newTarget(file, backupDirectory, clock);
        Files.copy(file, target);
        BackupTrim.trim(backupDirectory, stem(file), target, clock.instant(), Files::list);
        return Optional.of(target);
    }

    private static boolean holdsCopyOf(Path file, Path backupDirectory) throws IOException {
        Pattern own = BackupTrim.ownNames(stem(file));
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

    private static Path freeTarget(Path backupDirectory, String stamp) {
        Path candidate = backupDirectory.resolve(stamp + ".json");
        for (int suffix = 2; Files.exists(candidate); suffix++) {
            candidate = backupDirectory.resolve(stamp + "-" + suffix + ".json");
        }
        return candidate;
    }
}
