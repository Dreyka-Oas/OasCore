package oas.dreyka.oascore.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.Minecraft;
import oas.dreyka.oascore.client.screen.ConfigScreen;
import oas.dreyka.oascore.client.screen.model.ScreenModel;
import org.joml.Vector2i;
import org.lwjgl.glfw.GLFW;

public final class TestScreens {
    private static final int RELOAD_TICKS = 1200;

    private TestScreens() {
    }

    public static void useLanguage(ClientGameTestContext context, String code) {
        context.runOnClient(client -> {
            client.options.languageCode = code;
            client.getLanguageManager().setSelected(code);
            client.options.save();
        });
        context.runOnClient(Minecraft::reloadResourcePacks);
        context.waitFor(client -> client.getOverlay() == null, RELOAD_TICKS);
    }

    public static ConfigScreen openSettings(ClientGameTestContext context, String modId) {
        context.getInput().setCursorPos(0, 0);
        context.setScreen(() -> new ConfigScreen(null, modId));
        context.waitFor(client -> client.screen instanceof ConfigScreen screen
            && screen.model().state() != ScreenModel.State.WAITING);
        return context.computeOnClient(client -> (ConfigScreen) client.screen);
    }

    public static void pointAt(ClientGameTestContext context, Vector2i guiPoint) {
        int scale = context.computeOnClient(client -> client.getWindow().getGuiScale());
        context.getInput().setCursorPos(guiPoint.x() * scale, guiPoint.y() * scale);
        context.waitTicks(2);
    }

    public static void clickAt(ClientGameTestContext context, Vector2i guiPoint) {
        pointAt(context, guiPoint);
        context.getInput().pressMouse(GLFW.GLFW_MOUSE_BUTTON_LEFT);
        context.waitTick();
    }
}
