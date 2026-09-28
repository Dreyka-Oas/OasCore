package oas.dreyka.oascore.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.boot.text.LangFile;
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

    public ConfigLoad(Clock clock, OwnWrites ownWrites, ModTexts texts) {
        this.clock = clock;
        this.ownWrites = ownWrites;
        this.texts = texts;
    }

    public LoadReport load(ConfigPaths paths, ModSettings settings, Side side) {
        Path file = paths.file(side);
        List<LoadReport.Problem> problems = new ArrayList<>();
        try {
            if (side == Side.RULES) {
                LegacyConfig.moveIntoFolder(paths, clock).ifPresent(problems::add);
            }
            ConfigFileReader.Outcome outcome = ConfigFileReader.read(file, settings, side);
            problems.addAll(outcome.report().problems());
            if (outcome.status() == ConfigFileReader.Status.ABSENT) {
                LOGGER.info("{} has no {} yet, OasCore writes the defaults", settings.modId(), file.getFileName());
            }
            if (outcome.status() == ConfigFileReader.Status.UNREADABLE) {
                Path backup = ConfigBackup.moveAside(file, paths.backups(), clock);
                problems.add(new LoadReport.Problem(LoadReport.Kind.MOVED_TO_BACKUP, "", backup.getFileName().toString()));
            }
            outcome.found().forEach(ConfigFileReader.Found::store);
        } catch (IOException e) {
            LOGGER.error("OasCore could not prepare {}", file, e);
        }
        save(paths, settings, side);
        problems.forEach(problem -> LOGGER.warn("{}: {}", file.getFileName(), problem.describe()));
        return new LoadReport(file, problems);
    }

    public Reload reload(ConfigPaths paths, ModSettings settings, Side side) {
        Path file = paths.file(side);
        ConfigFileReader.Outcome outcome = ConfigFileReader.read(file, settings, side);
        if (outcome.status() == ConfigFileReader.Status.UNREADABLE) {
            LOGGER.warn("{} cannot be read, OasCore keeps the current values", file);
            return Reload.BROKEN;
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
        String content = ConfigFileWriter.render(settings, side);
        try {
            ownWrites.remember(file, content);
            if (!Files.isRegularFile(file) || !Files.readString(file).equals(content)) {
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
