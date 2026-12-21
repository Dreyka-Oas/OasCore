package oas.dreyka.oascore.gametest.screen;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import oas.dreyka.oascore.client.screen.ConfigScreen;
import oas.dreyka.oascore.client.screen.row.OptionRow;
import oas.dreyka.oascore.client.screen.widget.CommitBox;
import oas.dreyka.oascore.client.view.ViewButton;
import oas.dreyka.oascore.demo.DemoOptions;
import oas.dreyka.oascore.gametest.world.DemoRules;
import org.joml.Vector2i;

/** Screenshots of every state of the settings screen, looked at by hand after a run. */
public final class ScreenCaptures {
    private static final List<String> PARTICLE_KEYS = List.of("showParticles", "particleDensity");

    private ScreenCaptures() {
    }

    public static void everyState(ClientGameTestContext context, TestSingleplayerContext world, String language) {
        captureColumn(context, language);
        ScreenSteps.scrollToRow(context, TestScreens.openSettings(context, DemoOptions.MOD_ID), "workerThreads", "machine");
        context.takeScreenshot("oascore-machine-" + language);
        captureTooltip(context, language);
        captureRefusal(context, language);
        captureSearch(context, language);
        captureControls(context, world, language);
    }

    private static void captureControls(ClientGameTestContext context, TestSingleplayerContext world, String language) {
        DemoRules.edit(world, "sleepDistance", "100");
        DemoRules.edit(world, "enabled", "false");
        ConfigScreen screen = TestScreens.openSettings(context, DemoOptions.MOD_ID);
        ScreenSteps.scrollToRow(context, screen, "enabled", "general");
        context.takeScreenshot("oascore-toggle-off-" + language);
        OptionRow sendMode = ScreenSteps.readyRow(context, screen, "sendMode");
        TestScreens.clickAt(context, context.computeOnClient(client -> TestScreens.center(sendMode.widgets().getFirst())));
        TestScreens.pointAt(context, context.computeOnClient(client -> {
            Vector2i button = TestScreens.center(sendMode.widgets().getFirst());
            return new Vector2i(button.x(), button.y() + 22);
        }));
        context.takeScreenshot("oascore-popup-" + language);
        context.getInput().pressKey(InputConstants.KEY_ESCAPE);

        OptionRow sleep = ScreenSteps.readyRow(context, screen, "sleepDistance");
        ScreenSteps.check(context.computeOnClient(client -> ((ViewButton) sleep.widgets().getLast()).isShown()),
            "the reset button shown on a changed value");
        TestScreens.pointAt(context, context.computeOnClient(client -> TestScreens.center(sleep.widgets().getFirst())));
        context.takeScreenshot("oascore-hover-" + language);
        CommitBox box = ScreenSteps.openBox(context, screen, sleep);
        context.getInput().typeChars("5");
        context.takeScreenshot("oascore-exact-" + language);
        context.getInput().pressKey(InputConstants.KEY_ESCAPE);
        ScreenSteps.await(context, "Escape to put the slider back", client -> sleep.widgets().getFirst() != box);

        ConfigScreen fresh = TestScreens.openSettings(context, DemoOptions.MOD_ID);
        ScreenSteps.readyRow(context, fresh, "sleepDistance");
        context.getInput().pressKey(InputConstants.KEY_TAB);
        context.takeScreenshot("oascore-column-keyboard-" + language);
        DemoRules.edit(world, "sleepDistance", "48");
        DemoRules.edit(world, "enabled", "true");
        captureLongPopup(context, language);
    }

    private static void captureLongPopup(ClientGameTestContext context, String language) {
        ConfigScreen screen = TestScreens.openSettings(context, DemoOptions.MOD_ID);
        OptionRow sound = ScreenSteps.scrollToRow(context, screen, "wakeSound", "display");
        TestScreens.clickAt(context, context.computeOnClient(client -> TestScreens.center(sound.widgets().getFirst())));
        TestScreens.pointAt(context, context.computeOnClient(client -> {
            Vector2i button = TestScreens.center(sound.widgets().getFirst());
            return new Vector2i(button.x(), button.y() - 30);
        }));
        context.takeScreenshot("oascore-popup-above-" + language);
        double scroll = context.computeOnClient(client -> ScreenSteps.list(screen).scroll());
        context.runOnClient(client -> screen.resize(screen.width, screen.height));
        context.waitTick();
        context.runOnClient(client -> {
            ScreenSteps.check(screen.overlay().showsPopup(), "the popup kept open across a rebuild of the rows");
            ScreenSteps.check(ScreenSteps.list(screen).scroll() == scroll, "the scroll kept across a rebuild");
        });
        context.takeScreenshot("oascore-popup-rebuilt-" + language);
        context.getInput().pressKey(InputConstants.KEY_ESCAPE);
    }

    private static void captureColumn(ClientGameTestContext context, String language) {
        TestScreens.openSettings(context, DemoOptions.MOD_ID);
        context.takeScreenshot("oascore-config-" + language);
    }

    private static void captureTooltip(ClientGameTestContext context, String language) {
        ConfigScreen screen = TestScreens.openSettings(context, DemoOptions.MOD_ID);
        OptionRow row = ScreenSteps.scrollToRow(context, screen, "particleDensity", "display");
        TestScreens.pointAt(context, context.computeOnClient(client ->
            new Vector2i(row.left() + 10, row.middle())));
        context.takeScreenshot("oascore-tooltip-" + language);
    }

    private static void captureRefusal(ClientGameTestContext context, String language) {
        ConfigScreen screen = TestScreens.openSettings(context, DemoOptions.MOD_ID);
        ScreenSteps.refuse(context, screen, "sleepDistance", "999");
        context.takeScreenshot("oascore-refusal-" + language);
    }

    private static void captureSearch(ClientGameTestContext context, String language) {
        ConfigScreen screen = TestScreens.openSettings(context, DemoOptions.MOD_ID);
        ScreenSteps.readyRow(context, screen, "sleepDistance");
        context.getInput().typeChars("part");
        ScreenSteps.await(context, "the search shows the two demo particle settings only", client ->
            LayoutChecks.shownKeys(screen, DemoOptions.MOD_ID).equals(PARTICLE_KEYS));
        context.takeScreenshot("oascore-search-" + language);
    }

    public static void narrow(ClientGameTestContext context, String language) {
        context.getInput().resizeWindow(640, 480);
        ConfigScreen screen = TestScreens.openSettings(context, DemoOptions.MOD_ID);
        ScreenSteps.check(context.computeOnClient(client -> screen.width) == 320, "a 320 point wide screen");
        ScreenSteps.refuse(context, screen, "sleepDistance", "999");
        context.takeScreenshot("oascore-config-narrow-" + language);
        LayoutChecks.checkNothingOverlaps(context, screen);
        OptionRow sendMode = ScreenSteps.readyRow(context, screen, "sendMode");
        TestScreens.clickAt(context, context.computeOnClient(client -> TestScreens.center(sendMode.widgets().getFirst())));
        context.takeScreenshot("oascore-popup-narrow-" + language);
        context.getInput().pressKey(InputConstants.KEY_ESCAPE);
        OptionRow sleep = ScreenSteps.readyRow(context, screen, "sleepDistance");
        ScreenSteps.openBox(context, screen, sleep);
        context.getInput().typeChars("64");
        context.takeScreenshot("oascore-exact-narrow-" + language);
        context.getInput().pressKey(InputConstants.KEY_ESCAPE);
    }
}
