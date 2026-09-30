package oas.dreyka.oascore.config.io.backup;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

final class BackupTrim {
    private static final Logger LOGGER = LoggerFactory.getLogger("OasCore");
    private static final int KEPT = 5;

    private BackupTrim() {
    }

    static Pattern ownNames(String stem) {
        return Pattern.compile(Pattern.quote(stem) + "-\\d{8}-\\d{6}-\\d{3}(-\\d+)?\\.json");
    }

    static void trim(Path backupDirectory, String stem, Path made, Instant at, Listing listing) {
        Made latest = new Made(made, at);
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
