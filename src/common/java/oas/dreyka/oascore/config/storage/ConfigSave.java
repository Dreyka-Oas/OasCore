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
import oas.dreyka.oascore.config.io.write.ConfigFileWriter;
import oas.dreyka.oascore.config.io.ConfigPaths;
import oas.dreyka.oascore.config.io.LoadReport;
import oas.dreyka.oascore.config.io.backup.ConfigBackup;
import oas.dreyka.oascore.config.watch.OwnWrites;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Saves the files of a mod. A file that could not be read or backed up is never overwritten. */
public final class ConfigSave {
    private static final Logger LOGGER = LoggerFactory.getLogger("OasCore");
    private static final String NOT_BACKED_UP = "OasCore could not back up {}";

    private final Clock clock;
    private final OwnWrites ownWrites;
    private final Map<Path, Boolean> held = new ConcurrentHashMap<>();
    private final Set<Path> heldAndWarned = ConcurrentHashMap.newKeySet();
    private final Map<Path, String> broken = new ConcurrentHashMap<>();
    private final Set<Path> unsaved = ConcurrentHashMap.newKeySet();

    public ConfigSave(Clock clock, OwnWrites ownWrites) {
        this.clock = clock;
        this.ownWrites = ownWrites;
    }

    public void hold(Path file) {
        held.put(file, Files.exists(file, LinkOption.NOFOLLOW_LINKS));
    }

    public boolean rememberBroken(Path file) {
        String content;
        try {
            content = OwnWrites.fingerprint(file);
        } catch (IOException e) {
            content = "";
        }
        return !content.equals(broken.put(file, content));
    }

    public void rememberRead(Path file) {
        held.remove(file);
        heldAndWarned.remove(file);
        broken.remove(file);
    }

    public boolean upToDate(Path file) {
        return !held.containsKey(file) && !broken.containsKey(file) && !unsaved.contains(file);
    }

    public boolean save(ConfigPaths paths, ModSettings settings, Side side) {
        Path file = paths.file(side);
        if (held.getOrDefault(file, false) && !Files.exists(file, LinkOption.NOFOLLOW_LINKS)) {
            LOGGER.info("OasCore writes {} again, the file it left as it was is gone", file.getFileName());
            rememberRead(file);
        }
        if (broken.containsKey(file) && !held.containsKey(file)) {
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
            ownWrites.write(file, content, () -> ConfigFileWriter.writeIfChanged(file, content));
            unsaved.remove(file);
            return true;
        } catch (IOException e) {
            LOGGER.error("OasCore could not write {}", file, e);
            unsaved.add(file);
            return false;
        }
    }

    public boolean keepsWhatIsLeftOut(ConfigPaths paths, LoadReport report) {
        Path file = report.file();
        if (!report.needsCopyBeforeSave()) {
            return true;
        }
        try {
            ConfigBackup.copyAside(file, paths.backups(), clock).ifPresent(copy ->
                LOGGER.warn("OasCore copied {} to {} before saving over it", file.getFileName(), copy));
            return true;
        } catch (IOException e) {
            LOGGER.error(NOT_BACKED_UP, file, e);
            return false;
        }
    }

    private void moveBrokenAside(ConfigPaths paths, Path file) {
        if (Files.isDirectory(file)) {
            hold(file);
            return;
        }
        try {
            if (Files.exists(file)) {
                Path backup = ConfigBackup.moveAside(file, paths.backups(), clock);
                LOGGER.warn("OasCore moved the unreadable {} to {} before saving over it", file.getFileName(), backup);
            }
            broken.remove(file);
        } catch (IOException e) {
            LOGGER.error(NOT_BACKED_UP, file, e);
            hold(file);
        }
    }
}
