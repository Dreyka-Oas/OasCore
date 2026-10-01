package oas.dreyka.oascore.config;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import oas.dreyka.oascore.config.io.LoadReport;
import oas.dreyka.oascore.config.watch.BrokenFile;
import oas.dreyka.oascore.config.watch.ListenerFailure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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
        for (Consumer<ModSettings> listener : rulesChanged) {
            try {
                listener.accept(settings);
            } catch (Throwable e) {
                if (ListenerFailure.endsTheProgram(e)) {
                    throw e;
                }
                LOGGER.error("OasCore caught a failing rules changed listener of {}", settings.modId(), e);
            }
        }
    }

    void brokenFile(BrokenFile file) {
        for (Consumer<BrokenFile> listener : brokenFiles) {
            try {
                listener.accept(file);
            } catch (Throwable e) {
                if (ListenerFailure.endsTheProgram(e)) {
                    throw e;
                }
                LOGGER.error("OasCore caught a failing broken file listener of {}", file.modId(), e);
            }
        }
    }

    void problemsFound(String modId, LoadReport report) {
        for (BiConsumer<String, LoadReport> listener : problemsFound) {
            try {
                listener.accept(modId, report);
            } catch (Throwable e) {
                if (ListenerFailure.endsTheProgram(e)) {
                    throw e;
                }
                LOGGER.error("OasCore caught a failing problems found listener of {}", modId, e);
            }
        }
    }
}
