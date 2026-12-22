package oas.dreyka.oascore.config.io.backup;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Keeps the newest backups of a file and deletes the others. */
final class BackupTrim {
    static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");
    private static final Logger LOGGER = LoggerFactory.getLogger("OasCore");
    private static final int KEPT = 5;
    private static final String NOT_TRIMMED = "OasCore could not remove the old backups of {} in {}";
    private static final Comparator<Written> NEWEST_FIRST = Comparator.comparing(Written::name)
        .thenComparing(Written::path)
        .reversed();

    private BackupTrim() {
    }

    static void trim(Path backupDirectory, String stem, Path made, Disk disk) {
        Pattern own = BackupName.own(stem);
        List<Written> others = new ArrayList<>();
        try (Stream<Path> files = disk.list(backupDirectory)) {
            files.filter(file -> !file.equals(made))
                .forEach(file -> BackupName.of(file, own).ifPresent(name -> others.add(new Written(file, name))));
        } catch (IOException | UncheckedIOException e) {
            LOGGER.warn(NOT_TRIMMED, stem, backupDirectory, e);
            return;
        }
        others.sort(NEWEST_FIRST);
        List<IOException> failures = new ArrayList<>();
        for (Written old : others.subList(Math.min(KEPT - 1, others.size()), others.size())) {
            try {
                Files.deleteIfExists(old.path());
            } catch (IOException e) {
                failures.add(e);
            }
        }
        if (!failures.isEmpty()) {
            LOGGER.warn(NOT_TRIMMED, stem, backupDirectory, failures.get(0));
        }
    }

    interface Disk {
        Stream<Path> list(Path directory) throws IOException;
    }

    private record Written(Path path, BackupName name) {
    }
}
