package oas.dreyka.oascore.gametest.popup;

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
import oas.dreyka.oascore.gametest.world.DemoRules;
import oas.dreyka.oascore.gametest.world.WorldReady;
import org.joml.Vector2i;

public final class ListFieldClientGameTest implements FabricClientGameTest {
    private static final List<String> LANGUAGES = List.of("fr_fr", "en_us");
    private static final String WORDS = "[\"zombie\",\"skeleton\",\"ghost\",\"creeper\",\"spider\",\"husk\",\"cow\",\"pig\",\"sheep\"]";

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
            addRefuseRemove(context, screen, new ListCase<>("bannedWords", "ghast", "ghast", DemoOptions.BANNED_WORDS::get));
            addRefuseRemove(context, screen, new ListCase<>("highlightLevels", "7", 7, DemoOptions.HIGHLIGHT_LEVELS::get));
            addRefuseRemove(context, screen, new ListCase<>("hiddenNames", "Steve", "Steve", DemoOptions.HIDDEN_NAMES::get));
            context.setScreen(() -> null);
        }
    }

    private static void capture(ClientGameTestContext context, TestSingleplayerContext world, String name) {
        DemoRules.edit(world, "bannedWords", WORDS);
        editDisplay(context, "highlightLevels", "[1,5,9,12]");
        ConfigScreen screen = TestScreens.openSettings(context, DemoOptions.MOD_ID);
        OptionRow words = ScreenSteps.readyRow(context, screen, "bannedWords");
        context.takeScreenshot("oascore-list-closed-" + name);

        EntriesPopup panel = open(context, screen, words);
        ScreenRectangle ghost = context.computeOnClient(client -> panel.line(2));
        TestScreens.pointAt(context, new Vector2i(ghost.left() + 10, ghost.top() + ghost.height() / 2));
        context.takeScreenshot("oascore-list-open-" + name);

        context.getInput().typeChars("zombie");
        context.getInput().pressKey(InputConstants.KEY_RETURN);
        ScreenSteps.await(context, "zombie refused as a duplicate", client ->
            panel.refusal().map(Refusal::reason).filter(Refusal.Reason.DUPLICATE::equals).isPresent());
        context.takeScreenshot("oascore-list-refused-" + name);
        context.getInput().pressKey(InputConstants.KEY_ESCAPE);

        OptionRow levels = ScreenSteps.readyRow(context, screen, "highlightLevels");
        open(context, screen, levels);
        context.takeScreenshot("oascore-list-full-" + name);
        context.getInput().pressKey(InputConstants.KEY_ESCAPE);
        DemoRules.edit(world, "bannedWords", DemoOptions.BANNED_WORDS.format(DemoOptions.BANNED_WORDS.defaultValue()));
        editDisplay(context, "highlightLevels", "[1,5]");
    }

    private static <E> void addRefuseRemove(ClientGameTestContext context, ConfigScreen screen, ListCase<E> tried) {
        String key = tried.key();
        String typed = tried.typed();
        E added = tried.added();
        Supplier<List<E>> value = tried.value();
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
        TestScreens.clickAt(context, TestScreens.crossOf(line));
        ScreenSteps.await(context, removed + " removed from " + key, client ->
            value.get().size() == before - 1 && !value.get().contains(removed));
        ScreenSteps.check(context.computeOnClient(client -> screen.overlay().showsPopup()),
            "the panel of " + key + " still open after a removal");
        context.getInput().pressKey(InputConstants.KEY_ESCAPE);
    }

    private static EntriesPopup open(ClientGameTestContext context, ConfigScreen screen, OptionRow row) {
        ScreenSteps.openPopup(context, screen, row, "the panel of " + row.key() + " open");
        return current(context, screen);
    }

    private static EntriesPopup current(ClientGameTestContext context, ConfigScreen screen) {
        return context.computeOnClient(client -> (EntriesPopup) screen.overlay().popup().orElseThrow());
    }

    private static void editDisplay(ClientGameTestContext context, String key, String text) {
        context.runOnClient(client -> ConfigRegistry.global().edit(DemoOptions.MOD_ID, key, text, Side.DISPLAY));
    }

    private record ListCase<E>(String key, String typed, E added, Supplier<List<E>> value) {
    }
}
