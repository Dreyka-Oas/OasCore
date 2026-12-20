package oas.dreyka.oascore.gametest;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import oas.dreyka.oascore.gametest.world.OpenWorld;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.client.screen.ConfigScreen;
import oas.dreyka.oascore.client.screen.row.OptionRow;
import oas.dreyka.oascore.client.screen.widget.popup.entries.EntriesPopup;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.demo.DemoOptions;
import oas.dreyka.oascore.gametest.screen.ScreenSteps;
import oas.dreyka.oascore.gametest.screen.TestScreens;
import oas.dreyka.oascore.gametest.world.WorldReady;

public final class PendingEditClientGameTest implements FabricClientGameTest {
    private static final String KEY = "bannedWords";
    private static final int CROSS_INSET = 7;
    private static final int SETTLE_TICKS = 20;

    @Override
    public void runTest(ClientGameTestContext context) {
        context.getInput().resizeWindow(1920, 1080);
        try (OpenWorld open = OpenWorld.create(context)) {
            TestSingleplayerContext world = open.get();
            WorldReady.await(world);
            TestScreens.useLanguage(context, "fr_fr");
            useWords(world, "[\"creeper\",\"skeleton\",\"zombie\"]");
            ConfigScreen screen = TestScreens.openSettings(context, DemoOptions.MOD_ID);
            OptionRow row = ScreenSteps.readyRow(context, screen, KEY);
            TestScreens.clickAt(context, context.computeOnClient(client -> TestScreens.center(row.widgets().getFirst())));
            ScreenSteps.await(context, "the " + KEY + " panel open", client -> screen.overlay().showsPopup());
            context.runOnClient(client -> {
                removeLine(screen, 1);
                screen.resize(screen.width, screen.height);
                removeLine(screen, 0);
            });
            context.waitTicks(SETTLE_TICKS);
            context.takeScreenshot("oascore-list-rebuilt-while-waiting");
            List<String> kept = context.computeOnClient(client -> List.copyOf(DemoOptions.BANNED_WORDS.get()));
            String summary = context.computeOnClient(client -> ScreenSteps.list(screen).row(DemoOptions.MOD_ID, KEY)
                .map(shown -> shown.widgets().getFirst().getMessage().getString()).orElse(""));
            context.getInput().pressKey(InputConstants.KEY_ESCAPE);
            useWords(world, DemoOptions.BANNED_WORDS.format(DemoOptions.BANNED_WORDS.defaultValue()));
            context.setScreen(() -> null);
            ScreenSteps.check(kept.equals(List.of("zombie")) && summary.equals("zombie"), "both removals kept across a "
                + "rebuild, the server holding [zombie] (" + kept + ") and the rebuilt row reading zombie (" + summary + ")");
        }
    }

    private static void removeLine(ConfigScreen screen, int line) {
        ScreenRectangle cross = ((EntriesPopup) screen.overlay().popup().orElseThrow()).line(line);
        screen.mouseClicked(new MouseButtonEvent(cross.right() - CROSS_INSET, cross.top() + cross.height() / 2.0,
            new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0)), false);
    }

    private static void useWords(TestSingleplayerContext world, String json) {
        world.getServer().runOnServer(server -> ConfigRegistry.global().edit(DemoOptions.MOD_ID, KEY, json, Side.RULES));
    }
}
