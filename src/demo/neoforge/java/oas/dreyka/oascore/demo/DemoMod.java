package oas.dreyka.oascore.demo;

import net.neoforged.fml.common.Mod;

/** Entry of the demo mod, NeoForge. */
@Mod(DemoOptions.MOD_ID)
public final class DemoMod {
    public DemoMod() {
        DemoOptions.register();
    }
}
