package oas.dreyka.oascore.config.storage;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.LangFile;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.ModTexts;
import oas.dreyka.oascore.config.io.read.ConfigFileReader;
import oas.dreyka.oascore.config.io.write.ConfigFileWriter;
import oas.dreyka.oascore.config.io.ConfigPaths;
import oas.dreyka.oascore.config.io.write.ExplanationWriter;
import oas.dreyka.oascore.config.io.LoadReport;
import oas.dreyka.oascore.config.io.backup.ConfigBackup;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Loads the files of a mod and keeps what was wrong for the operators. */
public final class ConfigLoad {
    private static final Logger LOGGER = LoggerFactory.getLogger("OasCore");

    private final Clock clock;
    private final ConfigSave save;
    private final ModTexts texts;
    private final Map<String, LoadReport> rulesReports = new ConcurrentHashMap<>();

    public ConfigLoad(Clock clock, ConfigSave save, ModTexts texts) {
        this.clock = clock;
        this.save = save;
        this.texts = texts;
    }

    public LoadReport load(ConfigPaths paths, ModSettings settings, Side side) {
        Path file = paths.file(side);
        List<LoadReport.Problem> problems = new ArrayList<>();
        boolean legacyStays = side == Side.RULES && !moveLegacyAside(paths, problems);
        ConfigFileReader.Outcome outcome = ConfigFileReader.read(file, settings, side);
        problems.addAll(outcome.report().problems());
        boolean hold = legacyStays && outcome.status() == ConfigFileReader.Status.ABSENT;
        if (hold) {
            LOGGER.info("{} has no {} yet, OasCore uses the defaults and writes nothing until the old file moves in",
                settings.modId(), file.getFileName());
        } else if (outcome.status() == ConfigFileReader.Status.ABSENT) {
            LOGGER.info("{} has no {} yet, OasCore writes the defaults", settings.modId(), file.getFileName());
        }
        boolean folder = outcome.status() == ConfigFileReader.Status.FOLDER;
        if (folder || outcome.status() == ConfigFileReader.Status.UNREADABLE && !backUp(file, paths, problems)) {
            hold = true;
        }
        outcome.found().forEach(ConfigFileReader.Found::store);
        if (!save.keepsWhatIsLeftOut(paths, outcome.report())) {
            hold = true;
        }
        if (hold) {
            save.hold(file);
        } else {
            save.save(paths, settings, side);
        }
        ProblemLog.warn(file, problems);
        LoadReport report = new LoadReport(file, problems);
        if (side == Side.RULES) {
            rulesReports.put(settings.modId(), report);
        }
        return report;
    }

    private boolean moveLegacyAside(ConfigPaths paths, List<LoadReport.Problem> problems) {
        try {
            LegacyConfig.moveIntoFolder(paths, clock).ifPresent(problems::add);
            return true;
        } catch (IOException e) {
            LOGGER.error("OasCore could not move the old settings file {} aside, it stays where it is",
                paths.legacy().getFileName(), e);
            return false;
        }
    }

    private boolean backUp(Path file, ConfigPaths paths, List<LoadReport.Problem> problems) {
        try {
            Path backup = ConfigBackup.moveAside(file, paths.backups(), clock);
            problems.add(new LoadReport.Problem(LoadReport.Kind.MOVED_TO_BACKUP, "", backup.getFileName().toString()));
            return true;
        } catch (IOException e) {
            LOGGER.error("OasCore could not back up {}", file, e);
            return false;
        }
    }

    public Optional<LoadReport> lastRulesReport(String modId) {
        return Optional.ofNullable(rulesReports.get(modId));
    }

    public Reloaded reload(ConfigPaths paths, ModSettings settings, Side side) {
        Path file = paths.file(side);
        ConfigFileReader.Outcome outcome = ConfigFileReader.read(file, settings, side);
        LoadReport report = outcome.report();
        if (side == Side.RULES && report.hasProblems()) {
            rulesReports.put(settings.modId(), report);
        } else if (side == Side.RULES) {
            rulesReports.remove(settings.modId());
        }
        if (outcome.status() == ConfigFileReader.Status.UNREADABLE || outcome.status() == ConfigFileReader.Status.FOLDER) {
            ProblemLog.warn(file, report.problems());
            return new Reloaded(save.rememberBroken(file) ? Reload.BROKEN : Reload.STILL_BROKEN, report);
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
            if (save.keepsWhatIsLeftOut(paths, outcome.report())) {
                save.save(paths, settings, side);
            } else {
                save.hold(file);
            }
        }
        return new Reloaded(changed ? Reload.CHANGED : Reload.UNCHANGED, report);
    }

    public void explain(ConfigPaths paths, ModSettings settings, List<Side> sides) {
        String modId = settings.modId();
        String content = ExplanationWriter.render(settings, sides, texts.name(modId),
            new ExplanationWriter.English(texts.lang(modId, ModTexts.ENGLISH), LangFile.read(ModTexts.ENGLISH)));
        try {
            ConfigFileWriter.writeIfChanged(paths.explanation(), content);
        } catch (IOException e) {
            LOGGER.error("OasCore could not write {}", paths.explanation(), e);
        }
    }

    public enum Reload {
        UNCHANGED,
        CHANGED,
        BROKEN,
        STILL_BROKEN
    }

    public record Reloaded(Reload status, LoadReport report) {
    }
}
