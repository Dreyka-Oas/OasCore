package oas.dreyka.oascore.gametest.screen;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.game.GameScreens;
import oas.dreyka.oascore.client.screen.ConfigScreen;
import oas.dreyka.oascore.client.screen.model.ScreenModel;
import org.joml.Vector2i;

/** Finds and clicks what the tests need on a screen. */
public final class TestScreens {
    private static final int CROSS_INSET = 7;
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
        context.waitFor(client -> GameHud.overlay() == null, RELOAD_TICKS);
    }

    public static ConfigScreen openSettings(ClientGameTestContext context, String modId) {
        context.getInput().setCursorPos(0, 0);
        context.setScreen(() -> new ConfigScreen(null, modId));
        ScreenSteps.await(context, "the settings screen has the server's answer", client ->
            GameScreens.current() instanceof ConfigScreen screen && screen.model().state() != ScreenModel.State.WAITING);
        return context.computeOnClient(client -> (ConfigScreen) GameScreens.current());
    }

    public static void pointAt(ClientGameTestContext context, Vector2i guiPoint) {
        int scale = context.computeOnClient(client -> client.getWindow().getGuiScale());
        double x = guiPoint.x() * scale;
        double y = guiPoint.y() * scale;
        context.getInput().setCursorPos(x, y);
        ScreenSteps.await(context, "the pointer reaches " + guiPoint, client ->
            client.mouseHandler.getScaledXPos(client.getWindow()) == MouseHandler.getScaledXPos(client.getWindow(), x)
                && client.mouseHandler.getScaledYPos(client.getWindow()) == MouseHandler.getScaledYPos(client.getWindow(), y));
    }

    public static AbstractWidget widget(Screen screen, Component message) {
        return Screens.getWidgets(screen).stream()
            .filter(widget -> message.equals(widget.getMessage()))
            .findFirst()
            .orElseThrow();
    }

    public static Vector2i center(GuiEventListener widget) {
        return center(widget.getRectangle());
    }

    public static Vector2i center(ScreenRectangle area) {
        return new Vector2i(area.left() + area.width() / 2, area.top() + area.height() / 2);
    }

    /** Where the remove cross of a line of the list panel sits. */
    public static Vector2i crossOf(ScreenRectangle line) {
        return new Vector2i(line.right() - CROSS_INSET, line.top() + line.height() / 2);
    }

    public static void clickAt(ClientGameTestContext context, Vector2i guiPoint) {
        pointAt(context, guiPoint);
        context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
        context.waitTick();
    }
}
