package oas.dreyka.oascore.gametest;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.client.screen.ConfigScreen;
import oas.dreyka.oascore.client.screen.row.OptionRow;
import oas.dreyka.oascore.client.screen.widget.popup.grid.GridPopup;
import oas.dreyka.oascore.demo.DemoOptions;
import oas.dreyka.oascore.gametest.screen.ScreenSteps;
import oas.dreyka.oascore.gametest.screen.TestScreens;
import oas.dreyka.oascore.gametest.world.OpenWorld;
import oas.dreyka.oascore.gametest.world.WorldReady;
import org.joml.Vector2i;

/** Items and creatures picked in the grid, with the mouse and with the keyboard. */
public final class GridClientGameTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        context.getInput().resizeWindow(1920, 1080);
        try (OpenWorld open = OpenWorld.create(context)) {
            TestSingleplayerContext world = open.get();
            WorldReady.await(world);
            for (String language : List.of("fr_fr", "en_us")) {
                TestScreens.useLanguage(context, language);
                capture(context, language);
            }
            context.getInput().resizeWindow(640, 480);
            capture(context, "narrow");
            context.getInput().resizeWindow(1920, 1080);
            ConfigScreen screen = TestScreens.openSettings(context, DemoOptions.MOD_ID);
            clickAddsThenTakesOff(context, screen);
            refusesOneTooMany(context, screen);
            keyboardAdds(context, screen);
            neverOffersPlayers(context, screen);
            context.setScreen(() -> null);
        }
    }

    private static void capture(ClientGameTestContext context, String name) {
        ConfigScreen screen = TestScreens.openSettings(context, DemoOptions.MOD_ID);
        for (String key : List.of("softItems", "calmMobs")) {
            open(context, screen, key);
            context.takeScreenshot("oascore-grid-" + key + "-" + name);
            context.getInput().pressKey(InputConstants.KEY_ESCAPE);
        }
    }

    private static void clickAddsThenTakesOff(ClientGameTestContext context, ConfigScreen screen) {
        open(context, screen, "softItems");
        toggle(context, screen, "minecraft:glass", DemoOptions.SOFT_ITEMS::get, true);
        toggle(context, screen, "minecraft:glass", DemoOptions.SOFT_ITEMS::get, false);
        context.getInput().pressKey(InputConstants.KEY_ESCAPE);
    }

    private static void refusesOneTooMany(ClientGameTestContext context, ConfigScreen screen) {
        open(context, screen, "softItems");
        toggle(context, screen, "minecraft:glass", DemoOptions.SOFT_ITEMS::get, true);
        toggle(context, screen, "minecraft:sand", DemoOptions.SOFT_ITEMS::get, true);
        click(context, screen, "minecraft:stone");
        ScreenSteps.await(context, "a fifth item refused", client -> current(screen).refusal().map(Refusal::reason).isPresent());
        ScreenSteps.check(context.computeOnClient(client -> DemoOptions.SOFT_ITEMS.get().size() == 4), "softItems still at its limit");
        toggle(context, screen, "minecraft:glass", DemoOptions.SOFT_ITEMS::get, false);
        toggle(context, screen, "minecraft:sand", DemoOptions.SOFT_ITEMS::get, false);
        context.getInput().pressKey(InputConstants.KEY_ESCAPE);
    }

    private static void keyboardAdds(ClientGameTestContext context, ConfigScreen screen) {
        open(context, screen, "calmMobs");
        search(context, screen, "minecraft:ghast");
        context.getInput().pressKey(InputConstants.KEY_DOWN);
        context.getInput().pressKey(InputConstants.KEY_RETURN);
        ScreenSteps.await(context, "the ghast added from the keyboard", client -> DemoOptions.CALM_MOBS.get().contains("minecraft:ghast"));
        toggle(context, screen, "minecraft:ghast", DemoOptions.CALM_MOBS::get, false);
        context.getInput().pressKey(InputConstants.KEY_ESCAPE);
    }

    private static void neverOffersPlayers(ClientGameTestContext context, ConfigScreen screen) {
        open(context, screen, "calmMobs");
        search(context, screen, "minecraft:player");
        ScreenSteps.check(context.computeOnClient(client -> current(screen).cell("minecraft:player").isEmpty()), "no player in the grid");
        context.getInput().pressKey(InputConstants.KEY_ESCAPE);
    }

    private static void toggle(ClientGameTestContext context, ConfigScreen screen, String id, Supplier<List<String>> value, boolean held) {
        click(context, screen, id);
        ScreenSteps.await(context, id + (held ? " added" : " taken off"), client -> value.get().contains(id) == held);
        ScreenSteps.check(context.computeOnClient(client -> screen.overlay().showsPopup()), "the grid still open after a click");
    }

    private static void click(ClientGameTestContext context, ConfigScreen screen, String id) {
        search(context, screen, id);
        ScreenSteps.await(context, id + " shown", client -> current(screen).cell(id).isPresent());
        TestScreens.clickAt(context, context.computeOnClient(client -> center(current(screen).cell(id).orElseThrow())));
    }

    private static void search(ClientGameTestContext context, ConfigScreen screen, String typed) {
        while (context.computeOnClient(client -> !current(screen).typedText().isEmpty())) {
            context.getInput().pressKey(InputConstants.KEY_BACKSPACE);
        }
        context.getInput().typeChars(typed);
    }

    private static void open(ClientGameTestContext context, ConfigScreen screen, String key) {
        OptionRow row = ScreenSteps.readyRow(context, screen, key);
        TestScreens.clickAt(context, context.computeOnClient(client -> TestScreens.center(row.widgets().getFirst())));
        ScreenSteps.await(context, "the grid of " + key + " open", client -> screen.overlay().showsPopup());
    }

    private static Vector2i center(ScreenRectangle area) {
        return new Vector2i(area.left() + area.width() / 2, area.top() + area.height() / 2);
    }

    private static GridPopup current(ConfigScreen screen) {
        return (GridPopup) screen.overlay().popup().orElseThrow();
    }
}
