package oas.dreyka.oascore.config.io;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public final class ConfigBackup {
    public static final int KEPT = 5;
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");

    private ConfigBackup() {
    }

    public static Path moveAside(Path file, Path backupDirectory, Clock clock) throws IOException {
        Files.createDirectories(backupDirectory);
        String name = file.getFileName().toString();
        String stem = name.endsWith(".json") ? name.substring(0, name.length() - ".json".length()) : name;
        Path target = backupDirectory.resolve(stem + "-" + LocalDateTime.now(clock).format(STAMP) + ".json");
        Files.move(file, target, StandardCopyOption.REPLACE_EXISTING);
        trim(backupDirectory, stem);
        return target;
    }

    private static void trim(Path backupDirectory, String stem) throws IOException {
        Pattern own = Pattern.compile(Pattern.quote(stem) + "-\\d{8}-\\d{6}-\\d{3}\\.json");
        List<Path> backups;
        try (Stream<Path> files = Files.list(backupDirectory)) {
            backups = files.filter(file -> own.matcher(file.getFileName().toString()).matches())
                .sorted(Comparator.comparing((Path file) -> file.getFileName().toString()).reversed())
                .toList();
        }
        for (Path old : backups.subList(Math.min(KEPT, backups.size()), backups.size())) {
            Files.deleteIfExists(old);
        }
    }
}
