package oas.dreyka.oascore.gametest;

import oas.dreyka.oascore.gametest.screen.TestScreens;
import oas.dreyka.oascore.gametest.screen.ScreenSteps;
import oas.dreyka.oascore.gametest.demo.DemoOptions;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import oas.dreyka.oascore.client.screen.ConfigScreen;
import oas.dreyka.oascore.client.screen.row.OptionRow;
import oas.dreyka.oascore.gametest.demo.DemoOptions.SendMode;
import oas.dreyka.oascore.client.screen.widget.CommitBox;
import net.minecraft.client.gui.components.AbstractWidget;
import org.joml.Vector2i;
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
        aDoubleClickOpensTheExactEntry(context);
    }

    private static void aDoubleClickOpensTheExactEntry(ClientGameTestContext context) {
        ConfigScreen screen = TestScreens.openSettings(context, DemoOptions.MOD_ID);
        OptionRow row = ScreenSteps.readyRow(context, screen, "wakeChance");
        Vector2i slider = context.computeOnClient(client -> TestScreens.center(row.children().getFirst()));
        TestScreens.pointAt(context, slider);
        context.getInput().pressMouse(GLFW.GLFW_MOUSE_BUTTON_LEFT);
        context.getInput().pressMouse(GLFW.GLFW_MOUSE_BUTTON_LEFT);
        ScreenSteps.await(context, "a double click to swap the slider for the box", client ->
            row.children().getFirst() instanceof CommitBox box && box.isFocused());
        context.getInput().pressKey(GLFW.GLFW_KEY_ESCAPE);
        ScreenSteps.await(context, "Escape to bring the slider back", client ->
            !(row.children().getFirst() instanceof CommitBox));
        context.waitTicks(10);
        context.runOnClient(client -> {
            ScreenSteps.check(DemoOptions.WAKE_CHANCE.get() == 0.25, "the double click to send nothing, wakeChance "
                + DemoOptions.WAKE_CHANCE.get());
            ScreenSteps.check(((AbstractWidget) row.children().getFirst()).getMessage().getString().equals("0.25"),
                "the slider back on its stored value");
        });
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
