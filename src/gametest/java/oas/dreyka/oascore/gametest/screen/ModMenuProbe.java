package oas.dreyka.oascore.gametest.screen;

import oas.dreyka.oascore.demo.DemoOptions;
import com.terraformersmc.modmenu.ModMenu;
import net.minecraft.client.gui.screens.Screen;

/** Opens the settings of the demo mod the way Mod Menu does. */
public final class ModMenuProbe {
    private ModMenuProbe() {
    }

    public static Screen openDemoSettings() {
        return ModMenu.getConfigScreen(DemoOptions.MOD_ID, null);
    }
}
