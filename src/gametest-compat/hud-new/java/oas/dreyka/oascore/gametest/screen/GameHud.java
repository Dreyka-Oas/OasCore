package oas.dreyka.oascore.gametest.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.screens.Overlay;

/** The loading overlay and the chat. Both moved in 26.2. */
public final class GameHud {
    private GameHud() {
    }

    public static Overlay overlay() {
        return Minecraft.getInstance().gui.overlay();
    }

    public static ChatComponent chat() {
        return Minecraft.getInstance().gui.hud.getChat();
    }
}
