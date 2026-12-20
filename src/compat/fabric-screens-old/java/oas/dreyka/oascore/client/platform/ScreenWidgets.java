package oas.dreyka.oascore.client.platform;

import java.util.List;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;

/** The widgets of a screen, adding to the list puts one more on it. Fabric renamed the method in 26.1. */
public final class ScreenWidgets {
    private ScreenWidgets() {
    }

    public static List<AbstractWidget> of(Screen screen) {
        return Screens.getButtons(screen);
    }
}
