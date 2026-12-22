package oas.dreyka.oascore.client.screen.row;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Style;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.client.screen.EnglishScreen;
import oas.dreyka.oascore.client.screen.model.ScreenModel;
import oas.dreyka.oascore.client.screen.row.control.FlagsRow;
import oas.dreyka.oascore.client.sync.SettingEditor;
import oas.dreyka.oascore.client.view.ViewButton;
import oas.dreyka.oascore.config.EditKey;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.fixture.settings.FlagSettings;
import oas.dreyka.oascore.config.fixture.TestTexts;
import oas.dreyka.oascore.config.sync.SchemaBuilder;
import oas.dreyka.oascore.config.sync.payload.schema.ModSchema;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Checks the row of an option made of flags. */
class FlagsRowTest {
    /** The row of a 427 pixels wide screen, the usual window at its usual scale. */
    private static final int NARROWEST = 276;

    private final ModSettings settings = FlagSettings.standalone().settings;
    private final SettingEditor editor = (modId, key, text, done) -> {
        EditKey target = EditKey.of(key);
        done.accept(settings.find(target.option()).orElseThrow().submit(target.part(), text, () -> true, changed -> true));
    };
    private TestHost host;

    @BeforeAll
    static void bootstrap() {
        EnglishScreen.load();
    }

    @BeforeEach
    void openScreen() {
        ModSchema schema = SchemaBuilder.build(settings, Side.RULES, TestTexts.NONE, "en_us");
        host = new TestHost(ScreenModel.local(List.of(schema), List.of(), editor, editor));
        host.model().options("flags").forEach(line -> host.shown.add(new FlagsRow(host, "flags", line)));
    }

    @Test
    void aClickOnAGroupIsSeenByTheLinesThatFollowIt() {
        press("everything", 0);

        assertColors("everything", ChatFormatting.RED, ChatFormatting.GREEN, ChatFormatting.GREEN);
        assertColors("minecraft:zombie", ChatFormatting.DARK_RED, ChatFormatting.GRAY, ChatFormatting.GRAY);
        assertFalse(reset("minecraft:zombie").isShown());
    }

    @Test
    void aClickOnAFollowingLineMakesItAnExceptionAndTheArrowUndoesIt() {
        press("everything", 0);
        press("minecraft:zombie", 0);

        assertEquals("{\"everything\":[\"natural\"],\"minecraft:zombie\":[]}", value());
        assertColors("minecraft:zombie", ChatFormatting.GREEN, ChatFormatting.GREEN, ChatFormatting.GREEN);

        reset("minecraft:zombie").press();

        assertEquals("{\"everything\":[\"natural\"]}", value());
        assertColors("minecraft:zombie", ChatFormatting.DARK_RED, ChatFormatting.GRAY, ChatFormatting.GRAY);
    }

    @Test
    void theNearestLineAboveWithItsOwnFlagsWins() {
        press("everything", 0);
        press("preset:monsters", 0);
        press("preset:monsters", 1);

        assertColors("minecraft:zombie", ChatFormatting.GRAY, ChatFormatting.DARK_RED, ChatFormatting.GRAY);
        assertColors("minecraft:allay", ChatFormatting.DARK_RED, ChatFormatting.GRAY, ChatFormatting.GRAY);
    }

    @Test
    void aLineWithNothingAboveGoesBackToNoRuleOnceEverythingIsLetIn() {
        press("everything", 0);
        press("everything", 0);

        assertEquals("{}", value());
    }

    @Test
    void aButtonSaysWhichLineWhichFlagAndItsState() {
        press("minecraft:zombie", 1);

        assertEquals("Zombie: spawner: blocked button", EnglishScreen.title((Button) row("minecraft:zombie").widgets().get(1)));
    }

    @Test
    void everyButtonAndTheArrowFitSideBySide() {
        OptionRow row = row("minecraft:zombie");
        row.place(0, 0, NARROWEST);
        List<AbstractWidget> widgets = row.widgets();

        for (int index = 1; index < widgets.size(); index++) {
            AbstractWidget before = widgets.get(index - 1);
            assertTrue(before.getX() + before.getWidth() <= widgets.get(index).getX());
        }
        assertTrue(widgets.get(widgets.size() - 1).getX() + 20 <= NARROWEST);
    }

    @Test
    void everyNameFitsInItsButtonOnTheNarrowestRow() {
        OptionRow row = row("minecraft:zombie");
        row.place(0, 0, NARROWEST);

        for (AbstractWidget button : row.widgets().subList(0, FlagSettings.Way.values().length)) {
            assertTrue(host.getFont().width(button.getMessage()) + 4 <= button.getWidth());
        }
    }

    private void press(String line, int flag) {
        ((ViewButton) row(line).widgets().get(flag)).press();
    }

    private ViewButton reset(String line) {
        List<AbstractWidget> widgets = row(line).widgets();
        return (ViewButton) widgets.get(widgets.size() - 1);
    }

    private OptionRow row(String line) {
        return host.shown.stream().filter(row -> row.key().equals("rules/" + line)).findFirst().orElseThrow();
    }

    private String value() {
        return settings.find("rules").orElseThrow().currentText();
    }

    private void assertColors(String line, ChatFormatting... colors) {
        for (int index = 0; index < colors.length; index++) {
            assertEquals(Style.EMPTY.withColor(colors[index]).getColor(),
                row(line).widgets().get(index).getMessage().getStyle().getColor());
        }
    }
}
