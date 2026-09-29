package oas.dreyka.oascore.config.io;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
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
        Files.createDirectories(backupDirectory);
        String name = file.getFileName().toString();
        String stem = name.endsWith(".json") ? name.substring(0, name.length() - ".json".length()) : name;
        String stamp = stem + "-" + LocalDateTime.now(clock).format(STAMP);
        Path target = freeTarget(backupDirectory, stamp);
        Files.move(file, target);
        trim(backupDirectory, stem);
        return target;
    }

    private static Path freeTarget(Path backupDirectory, String stamp) {
        Path candidate = backupDirectory.resolve(stamp + ".json");
        for (int suffix = 2; Files.exists(candidate); suffix++) {
            candidate = backupDirectory.resolve(stamp + "-" + suffix + ".json");
        }
        return candidate;
    }

    private static void trim(Path backupDirectory, String stem) {
        Pattern own = Pattern.compile(Pattern.quote(stem) + "-\\d{8}-\\d{6}-\\d{3}(-\\d+)?\\.json");
        try (Stream<Path> files = Files.list(backupDirectory)) {
            List<Path> backups = files.filter(file -> own.matcher(file.getFileName().toString()).matches())
                .sorted(Comparator.comparing((Path file) -> file.getFileName().toString()).reversed())
                .toList();
            for (Path old : backups.subList(Math.min(KEPT, backups.size()), backups.size())) {
                Files.deleteIfExists(old);
            }
        } catch (IOException e) {
            LOGGER.warn("OasCore could not remove the old backups of {} in {}", stem, backupDirectory, e);
        }
    }
}
