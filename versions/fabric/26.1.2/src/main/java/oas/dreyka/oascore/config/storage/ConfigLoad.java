package oas.dreyka.oascore.config.storage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.boot.text.LangFile;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.ModTexts;
import oas.dreyka.oascore.config.io.ConfigBackup;
import oas.dreyka.oascore.config.io.ConfigFileReader;
import oas.dreyka.oascore.config.io.ConfigFileWriter;
import oas.dreyka.oascore.config.io.ConfigPaths;
import oas.dreyka.oascore.config.io.ExplanationWriter;
import oas.dreyka.oascore.config.io.LegacyConfig;
import oas.dreyka.oascore.config.io.LoadReport;
import oas.dreyka.oascore.config.watch.OwnWrites;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ConfigLoad {
    private static final Logger LOGGER = LoggerFactory.getLogger("OasCore");

    private final Clock clock;
    private final OwnWrites ownWrites;
    private final ModTexts texts;
    private final Set<Path> held = ConcurrentHashMap.newKeySet();
    private final Set<Path> heldAndWarned = ConcurrentHashMap.newKeySet();

    public ConfigLoad(Clock clock, OwnWrites ownWrites, ModTexts texts) {
        this.clock = clock;
        this.ownWrites = ownWrites;
        this.texts = texts;
    }

    public LoadReport load(ConfigPaths paths, ModSettings settings, Side side) {
        Path file = paths.file(side);
        List<LoadReport.Problem> problems = new ArrayList<>();
        boolean hold = false;
        if (side == Side.RULES) {
            try {
                LegacyConfig.moveIntoFolder(paths, clock).ifPresent(problems::add);
            } catch (IOException e) {
                LOGGER.error("OasCore could not move the old settings file of {} into its folder", settings.modId(), e);
                hold = true;
            }
        }
        ConfigFileReader.Outcome outcome = ConfigFileReader.read(file, settings, side);
        problems.addAll(outcome.report().problems());
        if (outcome.status() == ConfigFileReader.Status.ABSENT) {
            LOGGER.info("{} has no {} yet, OasCore writes the defaults", settings.modId(), file.getFileName());
        }
        if (outcome.status() == ConfigFileReader.Status.UNREADABLE) {
            try {
                Path backup = ConfigBackup.moveAside(file, paths.backups(), clock);
                problems.add(new LoadReport.Problem(LoadReport.Kind.MOVED_TO_BACKUP, "", backup.getFileName().toString()));
            } catch (IOException e) {
                LOGGER.error("OasCore could not back up {}", file, e);
                hold = true;
            }
        }
        outcome.found().forEach(ConfigFileReader.Found::store);
        if (hold) {
            held.add(file);
        } else {
            save(paths, settings, side);
        }
        problems.forEach(problem -> LOGGER.warn("{}: {}", file.getFileName(), problem.describe()));
        return new LoadReport(file, problems);
    }

    public Reload reload(ConfigPaths paths, ModSettings settings, Side side) {
        Path file = paths.file(side);
        ConfigFileReader.Outcome outcome = ConfigFileReader.read(file, settings, side);
        if (outcome.status() == ConfigFileReader.Status.UNREADABLE) {
            outcome.report().problems().forEach(problem -> LOGGER.warn("{}: {}", file.getFileName(), problem.describe()));
            return Reload.BROKEN;
        }
        if (outcome.status() == ConfigFileReader.Status.READ) {
            held.remove(file);
            heldAndWarned.remove(file);
        }
        boolean changed = false;
        for (ConfigFileReader.Found<?> found : outcome.found()) {
            changed |= found.store();
        }
        outcome.report().problems().forEach(problem -> LOGGER.warn("{}: {}", file.getFileName(), problem.describe()));
        if (outcome.report().hasProblems() || outcome.found().size() < settings.settings(side).size()) {
            save(paths, settings, side);
        }
        return changed ? Reload.CHANGED : Reload.UNCHANGED;
    }

    public void save(ConfigPaths paths, ModSettings settings, Side side) {
        Path file = paths.file(side);
        if (held.contains(file)) {
            if (heldAndWarned.add(file)) {
                LOGGER.warn("OasCore leaves {} as it is, changes apply until the game closes", file);
            }
            return;
        }
        String content = ConfigFileWriter.render(settings, side);
        try {
            ownWrites.remember(file, content);
            byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
            if (!Files.isRegularFile(file) || !Arrays.equals(Files.readAllBytes(file), bytes)) {
                ConfigFileWriter.write(file, content);
            }
        } catch (IOException e) {
            LOGGER.error("OasCore could not write {}", file, e);
        }
    }

    public void explain(ConfigPaths paths, ModSettings settings) {
        String modId = settings.modId();
        String content = ExplanationWriter.render(settings, texts.name(modId), texts.lang(modId, ModTexts.ENGLISH),
            LangFile.read(ModTexts.ENGLISH));
        try {
            ConfigFileWriter.write(paths.explanation(), content);
        } catch (IOException e) {
            LOGGER.error("OasCore could not write {}", paths.explanation(), e);
        }
    }

    public enum Reload {
        UNCHANGED,
        CHANGED,
        BROKEN
    }
}
