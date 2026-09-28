package oas.dreyka.oascore.config;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import oas.dreyka.oascore.config.watch.BrokenFile;

public final class ConfigEvents {
    private final List<Consumer<ModSettings>> rulesChanged = new CopyOnWriteArrayList<>();
    private final List<Consumer<BrokenFile>> brokenFiles = new CopyOnWriteArrayList<>();

    public void onRulesChanged(Consumer<ModSettings> listener) {
        rulesChanged.add(listener);
    }

    public void onBrokenFile(Consumer<BrokenFile> listener) {
        brokenFiles.add(listener);
    }

    void rulesChanged(ModSettings settings) {
        rulesChanged.forEach(listener -> listener.accept(settings));
    }

    void brokenFile(BrokenFile file) {
        brokenFiles.forEach(listener -> listener.accept(file));
    }
}
