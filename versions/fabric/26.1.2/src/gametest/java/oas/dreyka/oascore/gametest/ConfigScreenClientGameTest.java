package oas.dreyka.oascore.gametest;

import java.util.List;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.CommonComponents;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.client.screen.ConfigScreen;
import oas.dreyka.oascore.client.screen.row.OptionRow;
import oas.dreyka.oascore.client.screen.widget.CommitBox;
import oas.dreyka.oascore.config.ConfigRegistry;
import org.joml.Vector2i;
import org.lwjgl.glfw.GLFW;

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
            leaveTheBoxBy(context, world, "Escape", screen -> context.getInput().pressKey(GLFW.GLFW_KEY_ESCAPE));
            leaveTheBoxBy(context, world, "a click on Done", screen -> TestScreens.clickAt(context,
                context.computeOnClient(client -> center(doneButton(screen)))));
            leaveTheBoxBy(context, world, "a click on the sendMode button", screen -> {
                OptionRow sendMode = ScreenSteps.readyRow(context, screen, "sendMode");
                TestScreens.clickAt(context, context.computeOnClient(client -> center(sendMode.children().getFirst())));
            });
            useSleepDistance(world, "48");
            context.setScreen(() -> null);
        }
    }

    private static void leaveTheBoxBy(ClientGameTestContext context, TestSingleplayerContext world, String how,
                                      Consumer<ConfigScreen> leave) {
        useSleepDistance(world, "48");
        ConfigScreen screen = TestScreens.openSettings(context, DemoOptions.MOD_ID);
        OptionRow row = ScreenSteps.readyRow(context, screen, "sleepDistance");
        CommitBox box = row.valueBox().orElseThrow();
        ScreenSteps.focus(context, screen, row, box);
        context.runOnClient(client -> box.setValue(""));
        context.getInput().typeChars("100");
        leave.accept(screen);
        ScreenSteps.await(context, "sleepDistance reads 100 after " + how, client ->
            DemoOptions.SLEEP_DISTANCE.get() == 100);
    }

    private static void useSleepDistance(TestSingleplayerContext world, String text) {
        world.getServer().runOnServer(server ->
            ConfigRegistry.global().edit(DemoOptions.MOD_ID, "sleepDistance", text, Side.RULES));
    }

    private static AbstractWidget doneButton(ConfigScreen screen) {
        return screen.children().stream()
            .filter(Button.class::isInstance)
            .map(Button.class::cast)
            .filter(button -> CommonComponents.GUI_DONE.equals(button.getMessage()))
            .findFirst()
            .orElseThrow();
    }

    private static Vector2i center(GuiEventListener widget) {
        ScreenRectangle area = widget.getRectangle();
        return new Vector2i(area.left() + area.width() / 2, area.top() + area.height() / 2);
    }

    private static void captureColumn(ClientGameTestContext context, String language) {
        TestScreens.openSettings(context, DemoOptions.MOD_ID);
        context.takeScreenshot("oascore-config-" + language);
    }

    private static void captureTooltip(ClientGameTestContext context, String language) {
        ConfigScreen screen = TestScreens.openSettings(context, DemoOptions.MOD_ID);
        OptionRow row = ScreenSteps.readyRow(context, screen, "particleDensity");
        context.runOnClient(client -> ScreenSteps.list(screen).scrollTo(DemoOptions.MOD_ID, "display"));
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
