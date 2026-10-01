package oas.dreyka.oascore.gametest;

import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.ConfigScreen;
import oas.dreyka.oascore.client.screen.model.ScreenModel;
import org.joml.Vector2i;
import org.lwjgl.glfw.GLFW;

public final class EntryClientGameTest implements FabricClientGameTest {
    private static final List<String> LANGUAGES = List.of("fr_fr", "en_us");
    private static final Component PAUSE_BUTTON = Component.translatable("oascore.pause.button");

    @Override
    public void runTest(ClientGameTestContext context) {
        context.getInput().resizeWindow(1920, 1080);
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            world.getClientLevel().waitForChunksRender();
            for (String language : LANGUAGES) {
                TestScreens.useLanguage(context, language);
                openFromPauseMenu(context, language);
                openFromChat(context, language);
                if (FabricLoader.getInstance().isModLoaded("modmenu")) {
                    openFromModMenu(context, language);
                }
            }
            context.setScreen(() -> null);
        }
    }

    private static void openFromPauseMenu(ClientGameTestContext context, String language) {
        context.getInput().setCursorPos(0, 0);
        context.setScreen(() -> new PauseScreen(true));
        context.takeScreenshot("oascore-pause-" + language);
        AbstractWidget button = context.computeOnClient(client -> pauseButton(client.screen));
        TestScreens.pointAt(context, context.computeOnClient(client -> center(button)));
        ScreenSteps.await(context, "the OAS button tooltip is due on the next frame",
            client -> WidgetTooltips.dueOnNextFrame(button));
        context.takeScreenshot("oascore-pause-tooltip-" + language);
        context.clickScreenButton("oascore.pause.button");
        context.waitForScreen(ConfigScreen.class);
    }

    private static void openFromChat(ClientGameTestContext context, String language) {
        type(context, "/oas nothing");
        context.takeScreenshot("oascore-command-" + language);
        type(context, "/oas " + DemoOptions.MOD_ID);
        context.waitForScreen(ConfigScreen.class);
    }

    private static void openFromModMenu(ClientGameTestContext context, String language) {
        context.setScreen(ModMenuProbe::openDemoSettings);
        context.waitFor(client -> client.screen instanceof ConfigScreen screen
            && screen.model().state() != ScreenModel.State.WAITING);
        context.takeScreenshot("oascore-modmenu-" + language);
    }

    private static void type(ClientGameTestContext context, String line) {
        context.setScreen(() -> new ChatScreen("", false));
        context.getInput().typeChars(line);
        context.getInput().pressKey(GLFW.GLFW_KEY_ENTER);
        context.waitTicks(5);
    }

    private static AbstractWidget pauseButton(Screen screen) {
        return Screens.getWidgets(screen).stream()
            .filter(widget -> PAUSE_BUTTON.equals(widget.getMessage()))
            .findFirst()
            .orElseThrow();
    }

    private static Vector2i center(AbstractWidget widget) {
        return new Vector2i(widget.getX() + widget.getWidth() / 2, widget.getY() + widget.getHeight() / 2);
    }
}
