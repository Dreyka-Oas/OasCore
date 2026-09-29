package oas.dreyka.oascore.gametest;

import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import oas.dreyka.oascore.client.screen.ConfigScreen;
import oas.dreyka.oascore.client.screen.row.OptionRow;
import oas.dreyka.oascore.client.screen.widget.CommitBox;
import org.joml.Vector2i;
import org.lwjgl.glfw.GLFW;

public final class ConfigScreenClientGameTest implements FabricClientGameTest {
    private static final List<String> LANGUAGES = List.of("fr_fr", "en_us");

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
            context.setScreen(() -> null);
        }
    }

    private static void captureColumn(ClientGameTestContext context, String language) {
        TestScreens.openSettings(context, DemoOptions.MOD_ID);
        context.takeScreenshot("oascore-config-" + language);
    }

    private static void captureTooltip(ClientGameTestContext context, String language) {
        ConfigScreen screen = TestScreens.openSettings(context, DemoOptions.MOD_ID);
        context.runOnClient(client -> screen.scrollTo(DemoOptions.MOD_ID, "display"));
        TestScreens.pointAt(context, context.computeOnClient(client -> {
            OptionRow row = screen.row(DemoOptions.MOD_ID, "particleDensity").orElseThrow();
            return new Vector2i(row.getContentX() + 10, row.getContentYMiddle());
        }));
        context.takeScreenshot("oascore-tooltip-" + language);
    }

    private static void captureRefusal(ClientGameTestContext context, String language) {
        ConfigScreen screen = TestScreens.openSettings(context, DemoOptions.MOD_ID);
        CommitBox box = context.computeOnClient(client ->
            screen.row(DemoOptions.MOD_ID, "sleepDistance").orElseThrow().valueBox().orElseThrow());
        TestScreens.clickAt(context, context.computeOnClient(client ->
            new Vector2i(box.getX() + box.getWidth() / 2, box.getY() + box.getHeight() / 2)));
        context.runOnClient(client -> box.setValue(""));
        context.getInput().typeChars("999");
        context.getInput().pressKey(GLFW.GLFW_KEY_ENTER);
        context.waitFor(client -> screen.showsRefusal());
        context.takeScreenshot("oascore-refusal-" + language);
    }

    private static void captureSearch(ClientGameTestContext context, String language) {
        TestScreens.openSettings(context, DemoOptions.MOD_ID);
        context.getInput().typeChars("part");
        context.waitTicks(2);
        context.takeScreenshot("oascore-search-" + language);
    }
}
