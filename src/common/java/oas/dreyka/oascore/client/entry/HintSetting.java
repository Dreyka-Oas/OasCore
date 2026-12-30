package oas.dreyka.oascore.client.entry;

import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.api.option.BoolOption;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.Slot;

final class HintSetting {
    private static final String MOD_ID = "oascore";

    private final ConfigRegistry registry;
    private final BoolOption wanted;

    HintSetting(ConfigRegistry registry) {
        this.registry = registry;
        Slot<Boolean> slot = new Slot<>(true);
        wanted = new BoolOption("settingsHint", true, slot);
        ModSettings settings = registry.define(MOD_ID);
        settings.add("help", Side.DISPLAY, wanted, slot);
        registry.register(MOD_ID);
    }

    boolean takeTurn() {
        if (!wanted.get()) {
            return false;
        }
        registry.edit(MOD_ID, wanted.key(), wanted.format(false), Side.DISPLAY);
        return true;
    }
}
