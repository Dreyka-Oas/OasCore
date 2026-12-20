package oas.dreyka.oascore.client.game;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** The screen on display. It moved from Minecraft to Gui in 26.2. */
public final class GameScreens {
    private GameScreens() {
    }

    public static Screen current() {
        return Minecraft.getInstance().gui.screen();
    }

    public static void open(Screen screen) {
        Minecraft.getInstance().gui.setScreen(screen);
    }
}
