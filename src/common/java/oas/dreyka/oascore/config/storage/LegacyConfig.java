package oas.dreyka.oascore.config.storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.Optional;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.io.ConfigPaths;
import oas.dreyka.oascore.config.io.LoadReport;
import oas.dreyka.oascore.config.io.backup.ConfigBackup;

/** Moves the single file of older versions into the folder of the mod, or into the backups. */
public final class LegacyConfig {
    private LegacyConfig() {
    }

    public static Optional<LoadReport.Problem> moveIntoFolder(ConfigPaths paths, Clock clock) throws IOException {
        Path legacy = paths.legacy();
        if (!Files.isRegularFile(legacy)) {
            return Optional.empty();
        }
        Path rules = paths.file(Side.RULES);
        Path target;
        if (Files.exists(rules)) {
            target = ConfigBackup.moveAside(legacy, paths.backups(), clock);
            Files.deleteIfExists(legacy);
        } else {
            Files.createDirectories(paths.directory());
            target = Files.move(legacy, rules);
        }
        String movedTo = legacy.getParent().relativize(target).toString();
        return Optional.of(new LoadReport.Problem(LoadReport.Kind.LEGACY_MOVED, legacy.getFileName().toString(), movedTo));
    }
}
