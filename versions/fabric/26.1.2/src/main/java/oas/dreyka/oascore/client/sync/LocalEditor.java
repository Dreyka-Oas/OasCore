package oas.dreyka.oascore.client.sync;

import java.util.List;
import java.util.function.Consumer;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.EditOutcome;
import oas.dreyka.oascore.config.Setting;

public record LocalEditor(ConfigRegistry registry, List<Side> sides) implements SettingEditor {
    public LocalEditor(ConfigRegistry registry, Side side) {
        this(registry, List.of(side));
    }

    @Override
    public void submit(String modId, String key, String text, Consumer<EditOutcome> done) {
        Side side = registry.find(modId).flatMap(settings -> settings.find(key)).map(Setting::side)
            .filter(sides::contains).orElse(sides.getFirst());
        done.accept(registry.edit(modId, key, text, side));
    }
}
