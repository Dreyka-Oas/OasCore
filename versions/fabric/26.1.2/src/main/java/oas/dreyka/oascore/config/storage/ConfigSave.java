package oas.dreyka.oascore.config.storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.nio.file.LinkOption;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.io.ConfigBackup;
import oas.dreyka.oascore.config.io.ConfigFileWriter;
import oas.dreyka.oascore.config.io.ConfigPaths;
import oas.dreyka.oascore.config.watch.OwnWrites;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ConfigSave {
    private static final Logger LOGGER = LoggerFactory.getLogger("OasCore");

    private final Clock clock;
    private final OwnWrites ownWrites;
    private final Map<Path, Boolean> held = new ConcurrentHashMap<>();
    private final Set<Path> heldAndWarned = ConcurrentHashMap.newKeySet();
    private final Set<Path> broken = ConcurrentHashMap.newKeySet();

    public ConfigSave(Clock clock, OwnWrites ownWrites) {
        this.clock = clock;
        this.ownWrites = ownWrites;
    }

    public void hold(Path file) {
        held.put(file, Files.exists(file, LinkOption.NOFOLLOW_LINKS));
    }

    public void rememberBroken(Path file) {
        broken.add(file);
    }

    public void rememberRead(Path file) {
        held.remove(file);
        heldAndWarned.remove(file);
        broken.remove(file);
    }

    public boolean save(ConfigPaths paths, ModSettings settings, Side side) {
        Path file = paths.file(side);
        if (held.getOrDefault(file, false) && !Files.exists(file, LinkOption.NOFOLLOW_LINKS)) {
            LOGGER.info("OasCore writes {} again, the file it left as it was is gone", file.getFileName());
            rememberRead(file);
        }
        if (broken.contains(file) && !held.containsKey(file)) {
            moveBrokenAside(paths, file);
        }
        if (held.containsKey(file)) {
            if (heldAndWarned.add(file)) {
                LOGGER.warn("OasCore leaves {} as it is, changes apply until the game closes", file);
            }
            return false;
        }
        String content = ConfigFileWriter.render(settings, side);
        try {
            ownWrites.remember(file, content);
            ConfigFileWriter.writeIfChanged(file, content);
            return true;
        } catch (IOException e) {
            LOGGER.error("OasCore could not write {}", file, e);
            return false;
        }
    }

    private void moveBrokenAside(ConfigPaths paths, Path file) {
        try {
            if (Files.exists(file)) {
                Path backup = ConfigBackup.moveAside(file, paths.backups(), clock);
                LOGGER.warn("OasCore moved the unreadable {} to {} before saving over it", file.getFileName(), backup);
            }
            broken.remove(file);
        } catch (IOException e) {
            LOGGER.error("OasCore could not back up {}", file, e);
            hold(file);
        }
    }
}
