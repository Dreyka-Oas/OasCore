package oas.dreyka.oascore.config;

import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.io.LoadReport;
import oas.dreyka.oascore.config.storage.ConfigLoad;
import oas.dreyka.oascore.config.watch.BrokenFile;
import oas.dreyka.oascore.config.watch.ListenerFailure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Tells listeners about changed rules, broken files and problems found. */
public final class ConfigEvents {
    private static final Logger LOGGER = LoggerFactory.getLogger("OasCore");

    private final List<Consumer<ModSettings>> rulesChanged = new CopyOnWriteArrayList<>();
    private final List<Consumer<BrokenFile>> brokenFiles = new CopyOnWriteArrayList<>();
    private final List<BiConsumer<String, LoadReport>> problemsFound = new CopyOnWriteArrayList<>();

    public void onRulesChanged(Consumer<ModSettings> listener) {
        rulesChanged.add(listener);
    }

    public void onBrokenFile(Consumer<BrokenFile> listener) {
        brokenFiles.add(listener);
    }

    public void onProblemsFound(BiConsumer<String, LoadReport> listener) {
        problemsFound.add(listener);
    }

    void rulesChanged(ModSettings settings) {
        tell(rulesChanged, listener -> listener.accept(settings), "rules changed", settings.modId());
    }

    void brokenFile(BrokenFile file) {
        tell(brokenFiles, listener -> listener.accept(file), "broken file", file.modId());
    }

    void problemsFound(String modId, LoadReport report) {
        tell(problemsFound, listener -> listener.accept(modId, report), "problems found", modId);
    }

    /** Tells what a file edited by hand turned into once read again. */
    void reloaded(ModSettings settings, Path file, Side side, ConfigLoad.Reloaded result) {
        if (result.status() == ConfigLoad.Reload.BROKEN) {
            brokenFile(new BrokenFile(settings.modId(), file));
        } else if (result.status() != ConfigLoad.Reload.STILL_BROKEN && result.report().hasProblems()) {
            problemsFound(settings.modId(), result.report());
        }
        if (result.status() == ConfigLoad.Reload.CHANGED && side == Side.RULES) {
            rulesChanged(settings);
        }
    }

    private static <L> void tell(List<L> listeners, Consumer<L> call, String event, String modId) {
        for (L listener : listeners) {
            ListenerFailure.guarded(() -> call.accept(listener),
                e -> LOGGER.error("OasCore caught a failing {} listener of {}", event, modId, e));
        }
    }
}
