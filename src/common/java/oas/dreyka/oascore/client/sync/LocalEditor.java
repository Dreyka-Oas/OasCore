package oas.dreyka.oascore.client.sync;

import java.util.List;
import java.util.function.Consumer;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.EditKey;
import oas.dreyka.oascore.config.EditOutcome;
import oas.dreyka.oascore.config.Setting;

/** Applies an edit to the files of this computer. */
public record LocalEditor(ConfigRegistry registry, List<Side> sides) implements SettingEditor {
    public LocalEditor(ConfigRegistry registry, Side side) {
        this(registry, List.of(side));
    }

    @Override
    public void submit(String modId, String key, String text, Consumer<EditOutcome> done) {
        Side side = registry.find(modId).flatMap(settings -> settings.find(EditKey.of(key).option())).map(Setting::side)
            .filter(sides::contains).orElse(sides.get(0));
        done.accept(registry.edit(modId, key, text, side));
    }
}
