package oas.dreyka.oascore.client.sync;

import java.util.function.Consumer;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.EditOutcome;

public record LocalEditor(ConfigRegistry registry, Side side) implements SettingEditor {
    @Override
    public void submit(String modId, String key, String text, Consumer<EditOutcome> done) {
        done.accept(registry.edit(modId, key, text, side));
    }
}
