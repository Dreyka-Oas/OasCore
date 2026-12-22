package oas.dreyka.oascore.gametest.popup;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import oas.dreyka.oascore.client.game.GameScreens;
import oas.dreyka.oascore.gametest.world.OpenWorld;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import oas.dreyka.oascore.client.screen.ConfigScreen;
import oas.dreyka.oascore.client.screen.row.OptionRow;
import oas.dreyka.oascore.demo.DemoOptions;
import oas.dreyka.oascore.demo.DemoOptions.SendMode;
import oas.dreyka.oascore.gametest.screen.ScreenSteps;
import oas.dreyka.oascore.gametest.screen.TestScreens;
import oas.dreyka.oascore.gametest.world.DemoRules;
import org.joml.Vector2i;

/** Checks that a still pointer keeps the keyboard choice and that Tab stays in the list panel. */
public final class PopupKeysClientGameTest implements FabricClientGameTest {
    private static final int FIRST_ROW_OFFSET = 10;
    private static final int SETTLE_TICKS = 20;

    @Override
    public void runTest(ClientGameTestContext context) {
        context.getInput().resizeWindow(1920, 1080);
        try (OpenWorld open = OpenWorld.create(context)) {
            TestSingleplayerContext world = open.get();
            TestScreens.useLanguage(context, "fr_fr");
            DemoRules.edit(world, "sendMode", DemoOptions.SEND_MODE.format(SendMode.GROUPED));
            boolean keyboardKept = keyboardChoiceOutlivesAStillPointer(context);
            boolean tabKept = tabStaysInTheListField(context);
            DemoRules.edit(world, "sendMode", DemoOptions.SEND_MODE.format(SendMode.GROUPED));
            context.setScreen(() -> null);
            ScreenSteps.check(keyboardKept && tabKept, "the arrow choice picked under a still pointer (" + keyboardKept
                + ") and Tab kept inside the list panel with Escape closing the panel only (" + tabKept + ")");
        }
    }

    private static boolean keyboardChoiceOutlivesAStillPointer(ClientGameTestContext context) {
        ConfigScreen screen = TestScreens.openSettings(context, DemoOptions.MOD_ID);
        OptionRow row = ScreenSteps.readyRow(context, screen, "sendMode");
        TestScreens.pointAt(context, context.computeOnClient(client -> {
            ScreenRectangle button = row.widgets().getFirst().getRectangle();
            return new Vector2i(button.left() + button.width() / 2, button.bottom() + FIRST_ROW_OFFSET);
        }));
        ScreenSteps.focus(context, screen, row.widgets().getFirst());
        context.getInput().pressKey(InputConstants.KEY_RETURN);
        ScreenSteps.await(context, "the sendMode choices open", client -> screen.overlay().showsPopup());
        context.getInput().pressKey(InputConstants.KEY_DOWN);
        context.waitTicks(5);
        context.runOnClient(client -> screen.resize(screen.width, screen.height));
        context.waitTicks(5);
        context.takeScreenshot("oascore-popup-keyboard-kept");
        context.getInput().pressKey(InputConstants.KEY_RETURN);
        context.waitTicks(SETTLE_TICKS);
        return context.computeOnClient(client -> DemoOptions.SEND_MODE.get() == SendMode.ONE_BY_ONE);
    }

    private static boolean tabStaysInTheListField(ClientGameTestContext context) {
        ConfigScreen screen = TestScreens.openSettings(context, DemoOptions.MOD_ID);
        OptionRow mobs = ScreenSteps.readyRow(context, screen, "calmMobs");
        ScreenSteps.openPopup(context, screen, mobs, "the calmMobs panel open");
        context.getInput().pressKey(InputConstants.KEY_TAB);
        context.waitTicks(5);
        context.takeScreenshot("oascore-list-tab-kept");
        boolean openAfterTab = context.computeOnClient(client -> screen.overlay().showsPopup());
        context.getInput().pressKey(InputConstants.KEY_ESCAPE);
        context.waitTick();
        return openAfterTab && context.computeOnClient(client -> !screen.overlay().showsPopup() && GameScreens.current() == screen);
    }
}
