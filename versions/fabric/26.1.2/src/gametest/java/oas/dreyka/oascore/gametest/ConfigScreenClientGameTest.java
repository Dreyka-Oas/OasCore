package oas.dreyka.oascore.gametest;

import oas.dreyka.oascore.gametest.screen.TestScreens;
import oas.dreyka.oascore.gametest.screen.ScreenSteps;
import oas.dreyka.oascore.gametest.screen.LayoutChecks;
import oas.dreyka.oascore.gametest.demo.DemoOptions;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import oas.dreyka.oascore.gametest.world.OpenWorld;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.CommonComponents;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.client.screen.ConfigScreen;
import oas.dreyka.oascore.client.screen.row.OptionRow;
import oas.dreyka.oascore.client.screen.widget.CommitBox;
import oas.dreyka.oascore.client.screen.widget.NumberSlider;
import oas.dreyka.oascore.client.sync.ClientSync;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.io.ConfigPaths;
import org.joml.Vector2i;
import org.lwjgl.glfw.GLFW;

public final class ConfigScreenClientGameTest implements FabricClientGameTest {
    private static final List<String> LANGUAGES = List.of("fr_fr", "en_us");
    private static final List<String> PARTICLE_KEYS = List.of("showParticles", "particleDensity");

    @Override
    public void runTest(ClientGameTestContext context) {
        context.getInput().resizeWindow(1920, 1080);
        try (OpenWorld open = OpenWorld.create(context)) {
            TestSingleplayerContext world = open.get();
            world.getClientLevel().waitForChunksRender();
            displayHandEditsWaitForTheClientTick(context);
            for (String language : LANGUAGES) {
                TestScreens.useLanguage(context, language);
                captureColumn(context, language);
                ScreenSteps.scrollToRow(context, TestScreens.openSettings(context, DemoOptions.MOD_ID), "workerThreads", "machine");
                context.takeScreenshot("oascore-machine-" + language);
                captureTooltip(context, language);
                captureRefusal(context, language);
                captureSearch(context, language);
                captureControls(context, world, language);
            }
            for (String language : LANGUAGES) {
                TestScreens.useLanguage(context, language);
                captureNarrow(context, language);
            }
            TestScreens.useLanguage(context, "fr_fr");
            context.getInput().resizeWindow(1920, 1080);
            KeyboardChecks.run(context);
            escapeCancelsTheExactEntry(context, world);
            leaveTheBoxBy(context, world, "Enter", screen -> context.getInput().pressKey(GLFW.GLFW_KEY_ENTER));
            leaveTheBoxBy(context, world, "a click on Done", screen -> TestScreens.clickAt(context,
                context.computeOnClient(client -> TestScreens.center(TestScreens.widget(screen, CommonComponents.GUI_DONE)))));
            leaveTheBoxBy(context, world, "a click on the sendMode button", screen -> {
                OptionRow sendMode = ScreenSteps.readyRow(context, screen, "sendMode");
                TestScreens.clickAt(context, context.computeOnClient(client -> TestScreens.center(sendMode.children().getFirst())));
            });
            useSleepDistance(world, "48");
            context.setScreen(() -> null);
        }
    }

    private static void displayHandEditsWaitForTheClientTick(ClientGameTestContext context) {
        Path display = ConfigPaths.of(FabricLoader.getInstance().getConfigDir().resolve("oas"), DemoOptions.MOD_ID)
            .file(Side.DISPLAY);
        context.runOnClient(client -> {
            ClientSync.ticks().drain();
            replace(display, "\"showParticles\": true", "\"showParticles\": false");
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
            while (!ClientSync.ticks().hasPending() && System.nanoTime() < deadline) {
                LockSupport.parkNanos(TimeUnit.MILLISECONDS.toNanos(20));
            }
            ScreenSteps.check(ClientSync.ticks().hasPending() && DemoOptions.SHOW_PARTICLES.get(),
                "the display hand edit queued for OasCore's client tick, not applied before it");
        });
        ScreenSteps.await(context, "the client tick applies the display hand edit", client ->
            !DemoOptions.SHOW_PARTICLES.get());
        context.runOnClient(client -> replace(display, "\"showParticles\": false", "\"showParticles\": true"));
        ScreenSteps.await(context, "the display hand edit undone", client -> DemoOptions.SHOW_PARTICLES.get());
    }

    private static void replace(Path file, String from, String to) {
        try {
            Files.writeString(file, Files.readString(file).replace(from, to));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void leaveTheBoxBy(ClientGameTestContext context, TestSingleplayerContext world, String how,
                                      Consumer<ConfigScreen> leave) {
        useSleepDistance(world, "48");
        ConfigScreen screen = TestScreens.openSettings(context, DemoOptions.MOD_ID);
        OptionRow row = ScreenSteps.readyRow(context, screen, "sleepDistance");
        CommitBox box = ScreenSteps.openBox(context, screen, row);
        context.runOnClient(client -> box.setValue(""));
        context.getInput().typeChars("100");
        leave.accept(screen);
        ScreenSteps.await(context, "sleepDistance reads 100 after " + how, client ->
            DemoOptions.SLEEP_DISTANCE.get() == 100);
        ScreenSteps.check(context.computeOnClient(client -> row.children().getFirst() != box),
            "the slider back in place of the box after " + how);
    }

    private static void escapeCancelsTheExactEntry(ClientGameTestContext context, TestSingleplayerContext world) {
        useSleepDistance(world, "48");
        ConfigScreen screen = TestScreens.openSettings(context, DemoOptions.MOD_ID);
        OptionRow row = ScreenSteps.readyRow(context, screen, "sleepDistance");
        CommitBox box = ScreenSteps.openBox(context, screen, row);
        context.getInput().typeChars("0");
        context.getInput().pressKey(GLFW.GLFW_KEY_ESCAPE);
        context.waitTicks(5);
        context.runOnClient(client -> {
            ScreenSteps.check(client.screen == screen, "Escape in the box to leave the screen open");
            ScreenSteps.check(row.children().getFirst() instanceof NumberSlider slider && slider.isFocused()
                && slider.getMessage().getString().equals("48"), "the slider back, focused and still on 48");
            ScreenSteps.check(DemoOptions.SLEEP_DISTANCE.get() == 48, "nothing sent after Escape");
            ScreenSteps.check(!box.isFocused(), "the box left");
        });
        context.getInput().pressKey(GLFW.GLFW_KEY_ESCAPE);
        ScreenSteps.await(context, "the next Escape closes the screen", client -> client.screen != screen);
    }

    private static void captureControls(ClientGameTestContext context, TestSingleplayerContext world, String language) {
        useSleepDistance(world, "100");
        useRule(world, "enabled", "false");
        ConfigScreen screen = TestScreens.openSettings(context, DemoOptions.MOD_ID);
        ScreenSteps.scrollToRow(context, screen, "enabled", "general");
        context.takeScreenshot("oascore-toggle-off-" + language);
        OptionRow sendMode = ScreenSteps.readyRow(context, screen, "sendMode");
        TestScreens.clickAt(context, context.computeOnClient(client -> TestScreens.center(sendMode.children().getFirst())));
        TestScreens.pointAt(context, context.computeOnClient(client -> {
            Vector2i button = TestScreens.center(sendMode.children().getFirst());
            return new Vector2i(button.x(), button.y() + 22);
        }));
        context.takeScreenshot("oascore-popup-" + language);
        context.getInput().pressKey(GLFW.GLFW_KEY_ESCAPE);

        OptionRow sleep = ScreenSteps.readyRow(context, screen, "sleepDistance");
        ScreenSteps.check(context.computeOnClient(client -> ((AbstractWidget) sleep.children().getLast()).visible),
            "the reset button shown on a changed value");
        TestScreens.pointAt(context, context.computeOnClient(client -> TestScreens.center(sleep.children().getFirst())));
        context.takeScreenshot("oascore-hover-" + language);
        CommitBox box = ScreenSteps.openBox(context, screen, sleep);
        context.getInput().typeChars("5");
        context.takeScreenshot("oascore-exact-" + language);
        context.getInput().pressKey(GLFW.GLFW_KEY_ESCAPE);
        ScreenSteps.await(context, "Escape to put the slider back", client -> sleep.children().getFirst() != box);

        ConfigScreen fresh = TestScreens.openSettings(context, DemoOptions.MOD_ID);
        ScreenSteps.readyRow(context, fresh, "sleepDistance");
        context.getInput().pressKey(GLFW.GLFW_KEY_TAB);
        context.takeScreenshot("oascore-column-keyboard-" + language);
        useSleepDistance(world, "48");
        useRule(world, "enabled", "true");
        captureLongPopup(context, language);
    }

    private static void captureLongPopup(ClientGameTestContext context, String language) {
        ConfigScreen screen = TestScreens.openSettings(context, DemoOptions.MOD_ID);
        OptionRow sound = ScreenSteps.scrollToRow(context, screen, "wakeSound", "display");
        TestScreens.clickAt(context, context.computeOnClient(client -> TestScreens.center(sound.children().getFirst())));
        TestScreens.pointAt(context, context.computeOnClient(client -> {
            Vector2i button = TestScreens.center(sound.children().getFirst());
            return new Vector2i(button.x(), button.y() - 30);
        }));
        context.takeScreenshot("oascore-popup-above-" + language);
        double scroll = context.computeOnClient(client -> ScreenSteps.list(screen).scrollAmount());
        context.runOnClient(client -> screen.resize(screen.width, screen.height));
        context.waitTick();
        context.runOnClient(client -> {
            ScreenSteps.check(screen.overlay().showsPopup(), "the popup kept open across a rebuild of the rows");
            ScreenSteps.check(ScreenSteps.list(screen).scrollAmount() == scroll, "the scroll kept across a rebuild");
        });
        context.takeScreenshot("oascore-popup-rebuilt-" + language);
        context.getInput().pressKey(GLFW.GLFW_KEY_ESCAPE);
    }

    private static void useRule(TestSingleplayerContext world, String key, String text) {
        world.getServer().runOnServer(server -> ConfigRegistry.global().edit(DemoOptions.MOD_ID, key, text, Side.RULES));
    }

    private static void useSleepDistance(TestSingleplayerContext world, String text) {
        world.getServer().runOnServer(server ->
            ConfigRegistry.global().edit(DemoOptions.MOD_ID, "sleepDistance", text, Side.RULES));
    }

    private static void captureColumn(ClientGameTestContext context, String language) {
        TestScreens.openSettings(context, DemoOptions.MOD_ID);
        context.takeScreenshot("oascore-config-" + language);
    }

    private static void captureTooltip(ClientGameTestContext context, String language) {
        ConfigScreen screen = TestScreens.openSettings(context, DemoOptions.MOD_ID);
        OptionRow row = ScreenSteps.scrollToRow(context, screen, "particleDensity", "display");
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
        ScreenSteps.await(context, "the search shows the two demo particle settings only", client ->
            LayoutChecks.shownKeys(screen, DemoOptions.MOD_ID).equals(PARTICLE_KEYS));
        context.takeScreenshot("oascore-search-" + language);
    }

    private static void captureNarrow(ClientGameTestContext context, String language) {
        context.getInput().resizeWindow(640, 480);
        ConfigScreen screen = TestScreens.openSettings(context, DemoOptions.MOD_ID);
        ScreenSteps.check(context.computeOnClient(client -> screen.width) == 320, "a 320 point wide screen");
        ScreenSteps.refuse(context, screen, "sleepDistance", "999");
        context.takeScreenshot("oascore-config-narrow-" + language);
        LayoutChecks.checkNothingOverlaps(context, screen);
        OptionRow sendMode = ScreenSteps.readyRow(context, screen, "sendMode");
        TestScreens.clickAt(context, context.computeOnClient(client -> TestScreens.center(sendMode.children().getFirst())));
        context.takeScreenshot("oascore-popup-narrow-" + language);
        context.getInput().pressKey(GLFW.GLFW_KEY_ESCAPE);
        OptionRow sleep = ScreenSteps.readyRow(context, screen, "sleepDistance");
        ScreenSteps.openBox(context, screen, sleep);
        context.getInput().typeChars("64");
        context.takeScreenshot("oascore-exact-narrow-" + language);
        context.getInput().pressKey(GLFW.GLFW_KEY_ESCAPE);
    }
}
