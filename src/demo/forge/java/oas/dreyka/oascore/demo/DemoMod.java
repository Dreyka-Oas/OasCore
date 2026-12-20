package oas.dreyka.oascore.demo;

import net.minecraftforge.fml.common.Mod;

/** Entry of the demo mod, Forge. */
@Mod(DemoOptions.MOD_ID)
public final class DemoMod {
    public DemoMod() {
        DemoOptions.register();
    }
}
