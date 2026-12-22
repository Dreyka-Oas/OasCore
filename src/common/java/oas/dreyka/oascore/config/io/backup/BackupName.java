package oas.dreyka.oascore.config.io.backup;

import java.nio.file.Path;
import java.util.Comparator;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** The name of a backup: its time and a number, which also put backups in order. */
record BackupName(String stamp, int copy) implements Comparable<BackupName> {
    private static final Comparator<BackupName> WRITE_ORDER =
        Comparator.comparing(BackupName::stamp).thenComparingInt(BackupName::copy);

    static Pattern own(String stem) {
        return Pattern.compile(Pattern.quote(stem) + "-(\\d{8}-\\d{6}-\\d{3})(?:-(\\d{1,9}))?\\.json");
    }

    static Optional<BackupName> of(Path file, Pattern own) {
        Matcher name = own.matcher(file.getFileName().toString());
        if (!name.matches()) {
            return Optional.empty();
        }
        return Optional.of(new BackupName(name.group(1), name.group(2) == null ? 1 : Integer.parseInt(name.group(2))));
    }

    static BackupName next(Optional<BackupName> last, String clockStamp) {
        return last.filter(name -> name.stamp.compareTo(clockStamp) >= 0)
            .map(name -> new BackupName(name.stamp, name.copy + 1))
            .orElse(new BackupName(clockStamp, 1));
    }

    BackupName nextCopy() {
        return new BackupName(stamp, copy + 1);
    }

    String fileName(String stem) {
        return stem + "-" + stamp + (copy == 1 ? "" : "-" + copy) + ".json";
    }

    @Override
    public int compareTo(BackupName other) {
        return WRITE_ORDER.compare(this, other);
    }
}
