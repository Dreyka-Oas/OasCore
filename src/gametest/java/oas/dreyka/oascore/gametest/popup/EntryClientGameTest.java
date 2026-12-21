package oas.dreyka.oascore.gametest.popup;

import com.mojang.blaze3d.platform.InputConstants;
import oas.dreyka.oascore.client.game.GameScreens;
import oas.dreyka.oascore.gametest.screen.GameHud;
import oas.dreyka.oascore.gametest.screen.ModMenuProbe;
import oas.dreyka.oascore.gametest.screen.WidgetTooltips;
import oas.dreyka.oascore.gametest.screen.TestScreens;
import oas.dreyka.oascore.gametest.screen.ScreenSteps;
import oas.dreyka.oascore.demo.DemoOptions;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import oas.dreyka.oascore.gametest.world.OpenWorld;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.ConfigScreen;
import oas.dreyka.oascore.client.screen.model.ScreenModel;
import oas.dreyka.oascore.gametest.mixin.ChatComponentAccessor;
import oas.dreyka.oascore.gametest.world.WorldReady;

public final class EntryClientGameTest implements FabricClientGameTest {
    private static final List<String> LANGUAGES = List.of("fr_fr", "en_us");
    private static final Component PAUSE_BUTTON = Component.translatable("oascore.pause.button");

    @Override
    public void runTest(ClientGameTestContext context) {
        context.getInput().resizeWindow(1920, 1080);
        try (OpenWorld world = OpenWorld.create(context)) {
            WorldReady.await(world.get());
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
        AbstractWidget button = context.computeOnClient(client -> TestScreens.widget(GameScreens.current(), PAUSE_BUTTON));
        TestScreens.pointAt(context, context.computeOnClient(client -> TestScreens.center(button)));
        ScreenSteps.await(context, "the OAS button tooltip is due on the next frame",
            client -> WidgetTooltips.dueOnNextFrame(button));
        context.takeScreenshot("oascore-pause-tooltip-" + language);
        context.clickScreenButton("oascore.pause.button");
        context.waitForScreen(ConfigScreen.class);
    }

    private static void openFromChat(ClientGameTestContext context, String language) {
        type(context, "/oas nothing");
        String error = context.computeOnClient(client ->
            Component.translatable("oascore.command.unknown_mod", "nothing").getString());
        ScreenSteps.await(context, "the chat to read " + error, client -> lastChatLine(client).equals(error));
        context.takeScreenshot("oascore-command-" + language);
        type(context, "/oas " + DemoOptions.MOD_ID);
        context.waitForScreen(ConfigScreen.class);
        checkShowsTheDemo(context, "/oas " + DemoOptions.MOD_ID);
    }

    private static void openFromModMenu(ClientGameTestContext context, String language) {
        context.setScreen(ModMenuProbe::openDemoSettings);
        context.waitFor(client -> GameScreens.current() instanceof ConfigScreen screen
            && screen.model().state() != ScreenModel.State.WAITING);
        checkShowsTheDemo(context, "Mod Menu");
        context.takeScreenshot("oascore-modmenu-" + language);
    }

    private static void checkShowsTheDemo(ClientGameTestContext context, String opener) {
        String shown = context.computeOnClient(client -> ((ConfigScreen) GameScreens.current()).selectedMod());
        ScreenSteps.check(shown.equals(DemoOptions.MOD_ID), opener + " to open the screen on "
            + DemoOptions.MOD_ID + ", not on \"" + shown + "\"");
    }

    private static void type(ClientGameTestContext context, String line) {
        context.setScreen(() -> new ChatScreen("", false));
        context.getInput().typeChars(line);
        context.getInput().pressKey(InputConstants.KEY_RETURN);
        context.waitTicks(5);
    }

    private static String lastChatLine(Minecraft client) {
        List<GuiMessage> messages = ((ChatComponentAccessor) GameHud.chat()).oascore$allMessages();
        return messages.isEmpty() ? "" : messages.getFirst().content().getString();
    }
}
