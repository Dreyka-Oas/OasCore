package oas.dreyka.oascore.gametest;

import oas.dreyka.oascore.gametest.screen.TestScreens;
import oas.dreyka.oascore.gametest.screen.ScreenSteps;
import oas.dreyka.oascore.gametest.demo.DemoOptions;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import oas.dreyka.oascore.client.screen.ConfigScreen;
import oas.dreyka.oascore.client.screen.row.OptionRow;
import oas.dreyka.oascore.gametest.demo.DemoOptions.SendMode;
import org.lwjgl.glfw.GLFW;

final class KeyboardChecks {
    private KeyboardChecks() {
    }

    static void run(ClientGameTestContext context) {
        arrowsInTheColumnReachACategory(context);
        pickAChoice(context, GLFW.GLFW_KEY_DOWN, SendMode.ONE_BY_ONE);
        pickAChoice(context, GLFW.GLFW_KEY_UP, SendMode.GROUPED);
        theWheelClosesThePopup(context);
        escapeClosesThePopupThenTheScreen(context);
    }

    private static void arrowsInTheColumnReachACategory(ClientGameTestContext context) {
        ConfigScreen screen = TestScreens.openSettings(context, DemoOptions.MOD_ID);
        ScreenSteps.readyRow(context, screen, "sleepDistance");
        context.getInput().pressKey(GLFW.GLFW_KEY_TAB);
        for (int step = 0; step < 3; step++) {
            context.getInput().pressKey(GLFW.GLFW_KEY_DOWN);
        }
        ScreenSteps.await(context, "the arrows in the mod column scroll the list to a later category", client ->
            ScreenSteps.list(screen).scrollAmount() > 0);
    }

    private static void pickAChoice(ClientGameTestContext context, int arrow, SendMode expected) {
        ConfigScreen screen = openChoices(context);
        context.getInput().pressKey(arrow);
        context.getInput().pressKey(GLFW.GLFW_KEY_ENTER);
        ScreenSteps.await(context, "the keyboard picks " + expected, client -> DemoOptions.SEND_MODE.get() == expected);
        ScreenSteps.check(context.computeOnClient(client -> client.screen == screen), "the screen still open");
    }

    private static void theWheelClosesThePopup(ClientGameTestContext context) {
        ConfigScreen screen = openChoices(context);
        context.getInput().scroll(-1);
        context.getInput().pressKey(GLFW.GLFW_KEY_ESCAPE);
        ScreenSteps.await(context, "one Escape closes the screen once the wheel closed the popup", client ->
            client.screen != screen);
    }

    private static void escapeClosesThePopupThenTheScreen(ClientGameTestContext context) {
        ConfigScreen screen = openChoices(context);
        context.getInput().pressKey(GLFW.GLFW_KEY_ESCAPE);
        ScreenSteps.check(context.computeOnClient(client -> client.screen == screen),
            "the first Escape to close the popup only");
        context.getInput().pressKey(GLFW.GLFW_KEY_ESCAPE);
        ScreenSteps.await(context, "the second Escape closes the screen", client -> client.screen != screen);
    }

    private static ConfigScreen openChoices(ClientGameTestContext context) {
        ConfigScreen screen = TestScreens.openSettings(context, DemoOptions.MOD_ID);
        OptionRow row = ScreenSteps.readyRow(context, screen, "sendMode");
        ScreenSteps.focus(context, screen, row, row.children().getFirst());
        context.getInput().pressKey(GLFW.GLFW_KEY_ENTER);
        return screen;
    }
}
