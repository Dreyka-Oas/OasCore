package oas.dreyka.oascore.config.storage;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.boot.text.LangFile;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.ModTexts;
import oas.dreyka.oascore.config.io.ConfigBackup;
import oas.dreyka.oascore.config.io.ConfigFileReader;
import oas.dreyka.oascore.config.io.ConfigFileWriter;
import oas.dreyka.oascore.config.io.ConfigPaths;
import oas.dreyka.oascore.config.io.ExplanationWriter;
import oas.dreyka.oascore.config.io.LoadReport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ConfigLoad {
    private static final Logger LOGGER = LoggerFactory.getLogger("OasCore");

    private final Clock clock;
    private final ConfigSave save;
    private final ModTexts texts;

    public ConfigLoad(Clock clock, ConfigSave save, ModTexts texts) {
        this.clock = clock;
        this.save = save;
        this.texts = texts;
    }

    public LoadReport load(ConfigPaths paths, ModSettings settings, Side side) {
        Path file = paths.file(side);
        List<LoadReport.Problem> problems = new ArrayList<>();
        boolean legacyStays = false;
        if (side == Side.RULES) {
            try {
                LegacyConfig.moveIntoFolder(paths, clock).ifPresent(problems::add);
            } catch (IOException e) {
                LOGGER.error("OasCore could not move the old settings file {} aside, it stays where it is",
                    paths.legacy().getFileName(), e);
                legacyStays = true;
            }
        }
        ConfigFileReader.Outcome outcome = ConfigFileReader.read(file, settings, side);
        problems.addAll(outcome.report().problems());
        boolean hold = legacyStays && outcome.status() == ConfigFileReader.Status.ABSENT;
        if (hold) {
            LOGGER.info("{} has no {} yet, OasCore uses the defaults and writes nothing until the old file moves in",
                settings.modId(), file.getFileName());
        } else if (outcome.status() == ConfigFileReader.Status.ABSENT) {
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
        if (!keptBeforeRewrite(paths, outcome)) {
            hold = true;
        }
        if (hold) {
            save.hold(file);
        } else {
            save.save(paths, settings, side);
        }
        ProblemLog.warn(file, problems);
        return new LoadReport(file, problems);
    }

    public Reload reload(ConfigPaths paths, ModSettings settings, Side side) {
        Path file = paths.file(side);
        ConfigFileReader.Outcome outcome = ConfigFileReader.read(file, settings, side);
        if (outcome.status() == ConfigFileReader.Status.UNREADABLE) {
            ProblemLog.warn(file, outcome.report().problems());
            save.rememberBroken(file);
            return Reload.BROKEN;
        }
        if (outcome.status() == ConfigFileReader.Status.READ) {
            save.rememberRead(file);
        }
        boolean changed = false;
        for (ConfigFileReader.Found<?> found : outcome.found()) {
            changed |= found.store();
        }
        ProblemLog.warn(file, outcome.report().problems());
        if (outcome.report().hasProblems() || outcome.found().size() < settings.settings(side).size()) {
            if (keptBeforeRewrite(paths, outcome)) {
                save.save(paths, settings, side);
            } else {
                save.hold(file);
            }
        }
        return changed ? Reload.CHANGED : Reload.UNCHANGED;
    }

    private boolean keptBeforeRewrite(ConfigPaths paths, ConfigFileReader.Outcome outcome) {
        Path file = outcome.report().file();
        if (!outcome.report().leavesEntriesOut()) {
            return true;
        }
        try {
            ConfigBackup.copyAside(file, paths.backups(), clock).ifPresent(copy ->
                LOGGER.warn("OasCore copied {} to {} before leaving out what it could not use", file.getFileName(), copy));
            return true;
        } catch (IOException e) {
            LOGGER.error("OasCore could not back up {}", file, e);
            return false;
        }
    }

    public void explain(ConfigPaths paths, ModSettings settings, List<Side> sides) {
        String modId = settings.modId();
        String content = ExplanationWriter.render(settings, sides, texts.name(modId), texts.lang(modId, ModTexts.ENGLISH),
            LangFile.read(ModTexts.ENGLISH));
        try {
            ConfigFileWriter.writeIfChanged(paths.explanation(), content);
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
