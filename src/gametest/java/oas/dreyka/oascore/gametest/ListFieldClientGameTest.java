package oas.dreyka.oascore.gametest;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import oas.dreyka.oascore.gametest.world.OpenWorld;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.client.screen.ConfigScreen;
import oas.dreyka.oascore.client.screen.row.OptionRow;
import oas.dreyka.oascore.client.screen.widget.popup.entries.EntriesPopup;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.demo.DemoOptions;
import oas.dreyka.oascore.gametest.screen.ScreenSteps;
import oas.dreyka.oascore.gametest.screen.TestScreens;
import oas.dreyka.oascore.gametest.world.WorldReady;
import org.joml.Vector2i;

public final class ListFieldClientGameTest implements FabricClientGameTest {
    private static final List<String> LANGUAGES = List.of("fr_fr", "en_us");
    private static final String MOBS = "[\"minecraft:zombie\",\"minecraft:skeleton\",\"oasdemo:ghost\",\"minecraft:creeper\","
        + "\"minecraft:spider\",\"minecraft:husk\",\"minecraft:cow\",\"minecraft:pig\",\"minecraft:sheep\"]";

    @Override
    public void runTest(ClientGameTestContext context) {
        context.getInput().resizeWindow(1920, 1080);
        try (OpenWorld open = OpenWorld.create(context)) {
            TestSingleplayerContext world = open.get();
            WorldReady.await(world);
            for (String language : LANGUAGES) {
                TestScreens.useLanguage(context, language);
                capture(context, world, language);
            }
            context.getInput().resizeWindow(640, 480);
            for (String language : LANGUAGES) {
                TestScreens.useLanguage(context, language);
                capture(context, world, "narrow-" + language);
            }
            context.getInput().resizeWindow(1920, 1080);
            TestScreens.useLanguage(context, "fr_fr");
            ConfigScreen screen = TestScreens.openSettings(context, DemoOptions.MOD_ID);
            addRefuseRemove(context, screen, "calmMobs", "ghast", "minecraft:ghast", DemoOptions.CALM_MOBS::get);
            addRefuseRemove(context, screen, "highlightLevels", "7", 7, DemoOptions.HIGHLIGHT_LEVELS::get);
            addRefuseRemove(context, screen, "hiddenNames", "Steve", "Steve", DemoOptions.HIDDEN_NAMES::get);
            context.setScreen(() -> null);
        }
    }

    private static void capture(ClientGameTestContext context, TestSingleplayerContext world, String name) {
        edit(context, world, "calmMobs", MOBS, Side.RULES);
        edit(context, world, "highlightLevels", "[1,5,9,12]", Side.DISPLAY);
        ConfigScreen screen = TestScreens.openSettings(context, DemoOptions.MOD_ID);
        OptionRow mobs = ScreenSteps.readyRow(context, screen, "calmMobs");
        context.takeScreenshot("oascore-list-closed-" + name);

        EntriesPopup panel = open(context, screen, mobs);
        ScreenRectangle ghost = context.computeOnClient(client -> panel.line(2));
        TestScreens.pointAt(context, new Vector2i(ghost.left() + 10, ghost.top() + ghost.height() / 2));
        context.takeScreenshot("oascore-list-open-" + name);

        context.getInput().typeChars("zom");
        context.getInput().pressKey(InputConstants.KEY_DOWN);
        TestScreens.pointAt(context, new Vector2i(0, 0));
        context.takeScreenshot("oascore-list-suggestions-" + name);
        context.getInput().pressKey(InputConstants.KEY_ESCAPE);

        EntriesPopup again = open(context, screen, ScreenSteps.readyRow(context, screen, "calmMobs"));
        context.getInput().typeChars("zombie");
        context.getInput().pressKey(InputConstants.KEY_RETURN);
        ScreenSteps.await(context, "zombie refused as a duplicate", client ->
            again.refusal().map(Refusal::reason).filter(Refusal.Reason.DUPLICATE::equals).isPresent());
        context.takeScreenshot("oascore-list-refused-" + name);
        context.getInput().pressKey(InputConstants.KEY_ESCAPE);

        OptionRow levels = ScreenSteps.readyRow(context, screen, "highlightLevels");
        open(context, screen, levels);
        context.takeScreenshot("oascore-list-full-" + name);
        context.getInput().pressKey(InputConstants.KEY_ESCAPE);
        edit(context, world, "calmMobs", DemoOptions.CALM_MOBS.format(DemoOptions.CALM_MOBS.defaultValue()), Side.RULES);
        edit(context, world, "highlightLevels", "[1,5]", Side.DISPLAY);
    }

    private static <E> void addRefuseRemove(ClientGameTestContext context, ConfigScreen screen, String key, String typed,
                                            E added, Supplier<List<E>> value) {
        open(context, screen, ScreenSteps.readyRow(context, screen, key));
        context.getInput().typeChars(typed);
        context.getInput().pressKey(InputConstants.KEY_RETURN);
        ScreenSteps.await(context, key + " holds " + added, client -> value.get().contains(added));
        EntriesPopup kept = current(context, screen);
        ScreenSteps.await(context, "the box of " + key + " emptied once " + added + " is accepted", client ->
            kept.typedText().isEmpty());
        context.getInput().typeChars(typed);
        context.getInput().pressKey(InputConstants.KEY_RETURN);
        ScreenSteps.await(context, typed + " refused twice in " + key, client ->
            kept.refusal().map(Refusal::reason).filter(Refusal.Reason.DUPLICATE::equals).isPresent());
        ScreenSteps.check(context.computeOnClient(client -> value.get().stream().filter(added::equals).count() == 1),
            key + " to hold " + added + " once");
        E removed = context.computeOnClient(client -> value.get().getFirst());
        int before = context.computeOnClient(client -> value.get().size());
        EntriesPopup panel = current(context, screen);
        ScreenRectangle line = context.computeOnClient(client -> panel.line(0));
        TestScreens.clickAt(context, new Vector2i(line.right() - 7, line.top() + line.height() / 2));
        ScreenSteps.await(context, removed + " removed from " + key, client ->
            value.get().size() == before - 1 && !value.get().contains(removed));
        ScreenSteps.check(context.computeOnClient(client -> screen.overlay().showsPopup()),
            "the panel of " + key + " still open after a removal");
        context.getInput().pressKey(InputConstants.KEY_ESCAPE);
    }

    private static EntriesPopup open(ClientGameTestContext context, ConfigScreen screen, OptionRow row) {
        TestScreens.clickAt(context, context.computeOnClient(client -> TestScreens.center(row.widgets().getFirst())));
        ScreenSteps.await(context, "the panel of " + row.key() + " open", client -> screen.overlay().showsPopup());
        return current(context, screen);
    }

    private static EntriesPopup current(ClientGameTestContext context, ConfigScreen screen) {
        return context.computeOnClient(client -> (EntriesPopup) screen.overlay().popup().orElseThrow());
    }

    private static void edit(ClientGameTestContext context, TestSingleplayerContext world, String key, String text, Side side) {
        if (side == Side.RULES) {
            world.getServer().runOnServer(server -> ConfigRegistry.global().edit(DemoOptions.MOD_ID, key, text, side));
        } else {
            context.runOnClient(client -> ConfigRegistry.global().edit(DemoOptions.MOD_ID, key, text, side));
        }
    }
}
