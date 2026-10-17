package oas.dreyka.oascore.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import oas.dreyka.oascore.gametest.world.OpenWorld;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.client.screen.ConfigScreen;
import oas.dreyka.oascore.client.screen.row.OptionRow;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.gametest.demo.DemoOptions;
import oas.dreyka.oascore.gametest.demo.DemoOptions.SendMode;
import oas.dreyka.oascore.gametest.screen.ScreenSteps;
import oas.dreyka.oascore.gametest.screen.TestScreens;
import org.joml.Vector2i;
import org.lwjgl.glfw.GLFW;

public final class PopupKeysClientGameTest implements FabricClientGameTest {
    private static final int FIRST_ROW_OFFSET = 10;
    private static final int SETTLE_TICKS = 20;

    @Override
    public void runTest(ClientGameTestContext context) {
        context.getInput().resizeWindow(1920, 1080);
        try (OpenWorld open = OpenWorld.create(context)) {
            TestSingleplayerContext world = open.get();
            world.getClientLevel().waitForChunksRender();
            TestScreens.useLanguage(context, "fr_fr");
            useSendMode(world, SendMode.GROUPED);
            boolean keyboardKept = keyboardChoiceOutlivesAStillPointer(context);
            boolean tabKept = tabStaysInTheListField(context);
            useSendMode(world, SendMode.GROUPED);
            context.setScreen(() -> null);
            ScreenSteps.check(keyboardKept && tabKept, "the arrow choice picked under a still pointer (" + keyboardKept
                + ") and Tab kept inside the list panel with Escape closing the panel only (" + tabKept + ")");
        }
    }

    private static boolean keyboardChoiceOutlivesAStillPointer(ClientGameTestContext context) {
        ConfigScreen screen = TestScreens.openSettings(context, DemoOptions.MOD_ID);
        OptionRow row = ScreenSteps.readyRow(context, screen, "sendMode");
        TestScreens.pointAt(context, context.computeOnClient(client -> {
            ScreenRectangle button = row.children().getFirst().getRectangle();
            return new Vector2i(button.left() + button.width() / 2, button.bottom() + FIRST_ROW_OFFSET);
        }));
        ScreenSteps.focus(context, screen, row, row.children().getFirst());
        context.getInput().pressKey(GLFW.GLFW_KEY_ENTER);
        ScreenSteps.await(context, "the sendMode choices open", client -> screen.overlay().showsPopup());
        context.getInput().pressKey(GLFW.GLFW_KEY_DOWN);
        context.waitTicks(5);
        context.runOnClient(client -> screen.resize(screen.width, screen.height));
        context.waitTicks(5);
        context.takeScreenshot("oascore-popup-keyboard-kept");
        context.getInput().pressKey(GLFW.GLFW_KEY_ENTER);
        context.waitTicks(SETTLE_TICKS);
        return context.computeOnClient(client -> DemoOptions.SEND_MODE.get() == SendMode.ONE_BY_ONE);
    }

    private static boolean tabStaysInTheListField(ClientGameTestContext context) {
        ConfigScreen screen = TestScreens.openSettings(context, DemoOptions.MOD_ID);
        OptionRow mobs = ScreenSteps.readyRow(context, screen, "calmMobs");
        TestScreens.clickAt(context, context.computeOnClient(client -> TestScreens.center(mobs.children().getFirst())));
        ScreenSteps.await(context, "the calmMobs panel open", client -> screen.overlay().showsPopup());
        context.getInput().pressKey(GLFW.GLFW_KEY_TAB);
        context.waitTicks(5);
        context.takeScreenshot("oascore-list-tab-kept");
        boolean openAfterTab = context.computeOnClient(client -> screen.overlay().showsPopup());
        context.getInput().pressKey(GLFW.GLFW_KEY_ESCAPE);
        context.waitTick();
        return openAfterTab && context.computeOnClient(client -> !screen.overlay().showsPopup() && client.screen == screen);
    }

    private static void useSendMode(TestSingleplayerContext world, SendMode mode) {
        world.getServer().runOnServer(server -> ConfigRegistry.global().edit(DemoOptions.MOD_ID, "sendMode",
            DemoOptions.SEND_MODE.format(mode), Side.RULES));
    }
}
