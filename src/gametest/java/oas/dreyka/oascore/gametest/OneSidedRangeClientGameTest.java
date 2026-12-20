package oas.dreyka.oascore.gametest;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import oas.dreyka.oascore.client.game.GameScreens;
import oas.dreyka.oascore.gametest.world.OpenWorld;
import net.minecraft.client.input.CharacterEvent;
import oas.dreyka.oascore.api.option.ListOption;
import oas.dreyka.oascore.client.screen.ConfigScreen;
import oas.dreyka.oascore.client.screen.row.OptionRow;
import oas.dreyka.oascore.client.screen.widget.CommitBox;
import oas.dreyka.oascore.client.screen.widget.popup.entries.EntriesPopup;
import oas.dreyka.oascore.demo.DemoOptions;
import oas.dreyka.oascore.gametest.screen.ScreenSteps;
import oas.dreyka.oascore.gametest.screen.TestScreens;
import oas.dreyka.oascore.gametest.world.WorldReady;
import org.joml.Vector2i;

public final class OneSidedRangeClientGameTest implements FabricClientGameTest {
    private static final int CLEF = 0x1D11E;
    private static final int NAME_TAG_LENGTH = 16;

    @Override
    public void runTest(ClientGameTestContext context) {
        context.getInput().resizeWindow(1920, 1080);
        try (OpenWorld world = OpenWorld.create(context)) {
            WorldReady.await(world.get());
            for (String language : List.of("fr_fr", "en_us")) {
                TestScreens.useLanguage(context, language);
                captureRange(context, "trailLength", "at-least-" + language);
                captureRange(context, "fadeDelay", "at-most-" + language);
            }
            ConfigScreen screen = TestScreens.openSettings(context, DemoOptions.MOD_ID);
            typeIntoNameTag(context, screen);
            typeIntoBannedWords(context, screen);
            context.setScreen(() -> null);
        }
    }

    private static void captureRange(ClientGameTestContext context, String key, String name) {
        ConfigScreen screen = TestScreens.openSettings(context, DemoOptions.MOD_ID);
        OptionRow row = ScreenSteps.readyRow(context, screen, key);
        TestScreens.pointAt(context, context.computeOnClient(client ->
            new Vector2i(row.left() + 10, row.middle())));
        context.takeScreenshot("oascore-range-" + name);
    }

    private static void typeIntoNameTag(ClientGameTestContext context, ConfigScreen screen) {
        CommitBox box = ScreenSteps.openBox(context, screen, ScreenSteps.readyRow(context, screen, "nameTag"));
        String before = context.computeOnClient(client -> box.getValue());
        context.runOnClient(client -> box.setValue(""));
        typeClefs(context, NAME_TAG_LENGTH + 1);
        checkClefs(context.computeOnClient(client -> box.getValue()), NAME_TAG_LENGTH, "the name tag box");
        context.takeScreenshot("oascore-range-name-tag");
        context.runOnClient(client -> box.setValue(before));
    }

    private static void typeIntoBannedWords(ClientGameTestContext context, ConfigScreen screen) {
        OptionRow words = ScreenSteps.readyRow(context, screen, "bannedWords");
        TestScreens.clickAt(context, context.computeOnClient(client -> TestScreens.center(words.widgets().getFirst())));
        ScreenSteps.await(context, "the panel of bannedWords open", client -> screen.overlay().showsPopup());
        EntriesPopup panel = context.computeOnClient(client -> (EntriesPopup) screen.overlay().popup().orElseThrow());
        typeClefs(context, ListOption.LONGEST_ENTRY + 1);
        checkClefs(context.computeOnClient(client -> panel.typedText()), ListOption.LONGEST_ENTRY, "the entry box");
        context.takeScreenshot("oascore-range-long-entry");
        context.getInput().pressKey(InputConstants.KEY_ESCAPE);
    }

    private static void typeClefs(ClientGameTestContext context, int count) {
        context.runOnClient(client -> {
            for (int typed = 0; typed < count; typed++) {
                GameScreens.current().charTyped(new CharacterEvent(CLEF));
            }
        });
    }

    private static void checkClefs(String text, int expected, String what) {
        ScreenSteps.check(text.equals(Character.toString(CLEF).repeat(expected)),
            what + " to hold " + expected + " characters, not " + text.codePointCount(0, text.length()));
    }
}
