package oas.dreyka.oascore.gametest.demo;

import net.fabricmc.api.ModInitializer;
import oas.dreyka.oascore.api.OasConfig;

public final class DemoMod implements ModInitializer {
    @Override
    public void onInitialize() {
        OasConfig.register(DemoOptions.OPTIONS);
    }
}
