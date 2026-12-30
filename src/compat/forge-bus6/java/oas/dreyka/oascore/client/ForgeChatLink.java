package oas.dreyka.oascore.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Style;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.client.event.ScreenEvent;
import oas.dreyka.oascore.client.entry.SettingsHint;
import org.lwjgl.glfw.GLFW;

final class ForgeChatLink {
    private ForgeChatLink() {
    }

    static void follow(ScreenEvent.MouseButtonPressed.Pre event) {
        if (event.getButton() != GLFW.GLFW_MOUSE_BUTTON_LEFT || !(event.getScreen() instanceof ChatScreen) || Screen.hasShiftDown()) {
            return;
        }
        Style style = Minecraft.getInstance().gui.getChat().getClickedComponentStyleAt(event.getMouseX(), event.getMouseY());
        ClickEvent link = style == null ? null : style.getClickEvent();
        if (link != null && link.getAction() == ClickEvent.Action.RUN_COMMAND && link.getValue().equals(SettingsHint.COMMAND)) {
            event.setCanceled(ClientCommandHandler.runCommand(SettingsHint.COMMAND.substring(1)));
        }
    }
}
