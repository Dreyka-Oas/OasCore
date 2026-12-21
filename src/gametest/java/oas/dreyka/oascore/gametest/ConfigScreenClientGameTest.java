package oas.dreyka.oascore.gametest;

import com.mojang.blaze3d.platform.InputConstants;
import oas.dreyka.oascore.client.game.GameScreens;
import oas.dreyka.oascore.gametest.screen.TestScreens;
import oas.dreyka.oascore.gametest.screen.ScreenCaptures;
import oas.dreyka.oascore.gametest.screen.ScreenSteps;
import oas.dreyka.oascore.demo.DemoOptions;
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
import net.minecraft.network.chat.CommonComponents;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.client.screen.ConfigScreen;
import oas.dreyka.oascore.client.screen.row.OptionRow;
import oas.dreyka.oascore.client.screen.widget.CommitBox;
import oas.dreyka.oascore.client.screen.widget.NumberSlider;
import oas.dreyka.oascore.client.sync.ClientSync;
import oas.dreyka.oascore.gametest.world.DemoFiles;
import oas.dreyka.oascore.gametest.world.DemoRules;
import oas.dreyka.oascore.gametest.world.WorldReady;

public final class ConfigScreenClientGameTest implements FabricClientGameTest {
    private static final List<String> LANGUAGES = List.of("fr_fr", "en_us");

    @Override
    public void runTest(ClientGameTestContext context) {
        context.getInput().resizeWindow(1920, 1080);
        try (OpenWorld open = OpenWorld.create(context)) {
            TestSingleplayerContext world = open.get();
            WorldReady.await(world);
            displayHandEditsWaitForTheClientTick(context);
            for (String language : LANGUAGES) {
                TestScreens.useLanguage(context, language);
                ScreenCaptures.everyState(context, world, language);
            }
            for (String language : LANGUAGES) {
                TestScreens.useLanguage(context, language);
                ScreenCaptures.narrow(context, language);
            }
            TestScreens.useLanguage(context, "fr_fr");
            context.getInput().resizeWindow(1920, 1080);
            KeyboardChecks.run(context);
            escapeCancelsTheExactEntry(context, world);
            leaveTheBoxBy(context, world, "Enter", screen -> context.getInput().pressKey(InputConstants.KEY_RETURN));
            leaveTheBoxBy(context, world, "a click on Done", screen -> TestScreens.clickAt(context,
                context.computeOnClient(client -> TestScreens.center(TestScreens.widget(screen, CommonComponents.GUI_DONE)))));
            leaveTheBoxBy(context, world, "a click on the sendMode button", screen -> {
                OptionRow sendMode = ScreenSteps.readyRow(context, screen, "sendMode");
                TestScreens.clickAt(context, context.computeOnClient(client -> TestScreens.center(sendMode.widgets().getFirst())));
            });
            DemoRules.edit(world, "sleepDistance", "48");
            context.setScreen(() -> null);
        }
    }

    private static void displayHandEditsWaitForTheClientTick(ClientGameTestContext context) {
        Path display = DemoFiles.file(Side.DISPLAY);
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
        DemoRules.edit(world, "sleepDistance", "48");
        ConfigScreen screen = TestScreens.openSettings(context, DemoOptions.MOD_ID);
        OptionRow row = ScreenSteps.readyRow(context, screen, "sleepDistance");
        CommitBox box = ScreenSteps.openBox(context, screen, row);
        context.runOnClient(client -> box.setValue(""));
        context.getInput().typeChars("100");
        leave.accept(screen);
        ScreenSteps.await(context, "sleepDistance reads 100 after " + how, client ->
            DemoOptions.SLEEP_DISTANCE.get() == 100);
        ScreenSteps.check(context.computeOnClient(client -> row.widgets().getFirst() != box),
            "the slider back in place of the box after " + how);
    }

    private static void escapeCancelsTheExactEntry(ClientGameTestContext context, TestSingleplayerContext world) {
        DemoRules.edit(world, "sleepDistance", "48");
        ConfigScreen screen = TestScreens.openSettings(context, DemoOptions.MOD_ID);
        OptionRow row = ScreenSteps.readyRow(context, screen, "sleepDistance");
        CommitBox box = ScreenSteps.openBox(context, screen, row);
        context.getInput().typeChars("0");
        context.getInput().pressKey(InputConstants.KEY_ESCAPE);
        context.waitTicks(5);
        context.runOnClient(client -> {
            ScreenSteps.check(GameScreens.current() == screen, "Escape in the box to leave the screen open");
            ScreenSteps.check(row.widgets().getFirst() instanceof NumberSlider slider && slider.isFocused()
                && slider.getMessage().getString().equals("48"), "the slider back, focused and still on 48");
            ScreenSteps.check(DemoOptions.SLEEP_DISTANCE.get() == 48, "nothing sent after Escape");
            ScreenSteps.check(!box.isFocused(), "the box left");
        });
        context.getInput().pressKey(InputConstants.KEY_ESCAPE);
        ScreenSteps.await(context, "the next Escape closes the screen", client -> GameScreens.current() != screen);
    }
}
