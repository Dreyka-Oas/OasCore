package oas.dreyka.oascore.gametest.screen;

import oas.dreyka.oascore.gametest.demo.DemoOptions;
import com.terraformersmc.modmenu.ModMenu;
import net.minecraft.client.gui.screens.Screen;

public final class ModMenuProbe {
    private ModMenuProbe() {
    }

    public static Screen openDemoSettings() {
        return ModMenu.getConfigScreen(DemoOptions.MOD_ID, null);
    }
}
