package oas.dreyka.oascore.config.io.backup;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import oas.dreyka.oascore.config.io.ConfigPaths;

/** Puts a settings file in the backups before it is rewritten. */
public final class ConfigBackup {
    private ConfigBackup() {
    }

    public static Path moveAside(Path file, Path backupDirectory, Clock clock) throws IOException {
        return moveAside(file, backupDirectory, clock, Files::list);
    }

    static Path moveAside(Path file, Path backupDirectory, Clock clock, BackupTrim.Disk disk) throws IOException {
        Path target = newTarget(file, backupDirectory, clock);
        if (Files.isSymbolicLink(file)) {
            Files.copy(file, target);
        } else {
            Files.move(file, target);
        }
        BackupTrim.trim(backupDirectory, stem(file), target, disk);
        return target;
    }

    public static Optional<Path> copyAside(Path file, Path backupDirectory, Clock clock) throws IOException {
        if (Files.isDirectory(backupDirectory) && holdsCopyOf(file, backupDirectory)) {
            return Optional.empty();
        }
        Path target = newTarget(file, backupDirectory, clock);
        Files.copy(file, target);
        BackupTrim.trim(backupDirectory, stem(file), target, Files::list);
        return Optional.of(target);
    }

    private static boolean holdsCopyOf(Path file, Path backupDirectory) throws IOException {
        Pattern own = BackupName.own(stem(file));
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
        String stem = stem(file);
        Pattern own = BackupName.own(stem);
        Optional<BackupName> last;
        try (Stream<Path> files = Files.list(backupDirectory)) {
            last = files.flatMap(backup -> BackupName.of(backup, own).stream()).max(Comparator.naturalOrder());
        }
        BackupName name = BackupName.next(last, LocalDateTime.now(clock).format(BackupTrim.STAMP));
        while (Files.exists(backupDirectory.resolve(name.fileName(stem)), LinkOption.NOFOLLOW_LINKS)) {
            name = name.nextCopy();
        }
        return backupDirectory.resolve(name.fileName(stem));
    }

    private static String stem(Path file) {
        String name = file.getFileName().toString();
        return name.endsWith(ConfigPaths.JSON) ? name.substring(0, name.length() - ConfigPaths.JSON.length()) : name;
    }
}
