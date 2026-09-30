package oas.dreyka.oascore.gametest;

import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import oas.dreyka.oascore.client.screen.ConfigScreen;
import oas.dreyka.oascore.client.screen.row.OptionRow;
import org.joml.Vector2i;

public final class ConfigScreenClientGameTest implements FabricClientGameTest {
    private static final List<String> LANGUAGES = List.of("fr_fr", "en_us");
    private static final List<String> PARTICLE_KEYS = List.of("showParticles", "particleDensity");

    @Override
    public void runTest(ClientGameTestContext context) {
        context.getInput().resizeWindow(1920, 1080);
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            world.getClientLevel().waitForChunksRender();
            for (String language : LANGUAGES) {
                TestScreens.useLanguage(context, language);
                captureColumn(context, language);
                captureTooltip(context, language);
                captureRefusal(context, language);
                captureSearch(context, language);
            }
            TestScreens.useLanguage(context, "fr_fr");
            captureNarrow(context);
            context.getInput().resizeWindow(1920, 1080);
            KeyboardChecks.run(context);
            context.setScreen(() -> null);
        }
    }

    private static void captureColumn(ClientGameTestContext context, String language) {
        TestScreens.openSettings(context, DemoOptions.MOD_ID);
        context.takeScreenshot("oascore-config-" + language);
    }

    private static void captureTooltip(ClientGameTestContext context, String language) {
        ConfigScreen screen = TestScreens.openSettings(context, DemoOptions.MOD_ID);
        OptionRow row = ScreenSteps.readyRow(context, screen, "particleDensity");
        context.runOnClient(client -> screen.scrollTo(DemoOptions.MOD_ID, "display"));
        TestScreens.pointAt(context, context.computeOnClient(client ->
            new Vector2i(row.getContentX() + 10, row.getContentYMiddle())));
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
        ScreenSteps.await(context, "the search shows the two particle settings only", client ->
            ScreenSteps.shownKeys(screen).equals(PARTICLE_KEYS));
        context.takeScreenshot("oascore-search-" + language);
    }

    private static void captureNarrow(ClientGameTestContext context) {
        context.getInput().resizeWindow(640, 480);
        ConfigScreen screen = TestScreens.openSettings(context, DemoOptions.MOD_ID);
        ScreenSteps.check(context.computeOnClient(client -> screen.width) == 320, "a 320 point wide screen");
        ScreenSteps.refuse(context, screen, "sleepDistance", "999");
        context.takeScreenshot("oascore-config-narrow-fr_fr");
        ScreenSteps.checkNothingOverlaps(context, screen);
    }
}
