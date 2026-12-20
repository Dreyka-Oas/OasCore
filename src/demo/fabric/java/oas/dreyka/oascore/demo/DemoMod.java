package oas.dreyka.oascore.demo;

import net.fabricmc.api.ModInitializer;

/** Entry of the demo mod, Fabric. */
public final class DemoMod implements ModInitializer {
    @Override
    public void onInitialize() {
        DemoOptions.register();
    }
}
