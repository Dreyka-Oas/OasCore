package oas.dreyka.oascore.client.screen.row;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import oas.dreyka.oascore.client.screen.EnglishScreen;
import oas.dreyka.oascore.client.screen.model.ScreenModel;
import oas.dreyka.oascore.client.screen.row.control.ChoiceRow;
import oas.dreyka.oascore.client.screen.row.control.ToggleRow;
import oas.dreyka.oascore.client.screen.widget.popup.Popup;
import oas.dreyka.oascore.client.sync.RemoteEditor;
import oas.dreyka.oascore.client.sync.SettingEditor;
import oas.dreyka.oascore.client.view.KeyPress;
import oas.dreyka.oascore.client.view.ViewButton;
import oas.dreyka.oascore.config.sync.payload.EditRulePayload;
import oas.dreyka.oascore.config.sync.payload.schema.OptionSchema;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Checks the controls of a row, and what it shows when an edit cannot leave. */
class OptionRowTest {
    private static final SettingEditor OFFLINE = (modId, key, text, done) -> {
        throw new IllegalStateException("Cannot send packets when not in game!");
    };

    private static final OptionSchema SEND_MODE = new OptionSchema("sendMode", "general", "General", false,
        OptionSchema.Kind.CHOICE, "Send mode", "", "grouped", "grouped", "", "", 0, List.of("grouped", "one_by_one"),
        List.of("Grouped", "One by one"));

    @BeforeAll
    static void bootstrap() {
        EnglishScreen.load();
    }

    @Test
    void anEditThatCannotLeaveIsShownOnTheStatusLineAndUndone() {
        assertShownAsNotSent(OFFLINE);
    }

    @Test
    void aRuleEditWithNoServerIsShownAsNotSent() {
        List<EditRulePayload> sent = new ArrayList<>();

        assertShownAsNotSent(new RemoteEditor(sent::add));

        assertTrue(sent.isEmpty());
    }

    private static void assertShownAsNotSent(SettingEditor editor) {
        OptionSchema option = new OptionSchema("enabled", "general", "General", false, OptionSchema.Kind.BOOL,
            "Enabled", "", "true", "true", "", "", 0, List.of(), List.of());
        TestHost host = new TestHost(ScreenModel.awaitingServer(List.of(), editor, editor));
        ToggleRow row = new ToggleRow(host, "demo", option);
        ViewButton toggle = (ViewButton) row.widgets().get(0);

        toggle.press();

        TranslatableContents line = (TranslatableContents) host.refusal.orElseThrow().getContents();
        assertEquals("oascore.refusal.line", line.getKey());
        Component reason = (Component) line.getArgs()[2];
        assertEquals("oascore.screen.not_sent", ((TranslatableContents) reason.getContents()).getKey());
        assertEquals(CommonComponents.OPTION_ON, toggle.getMessage());
    }

    @Test
    void theToggleReadsOnInWhiteAndOffInGrey() {
        TestHost host = new TestHost(ScreenModel.awaitingServer(List.of(), OFFLINE, OFFLINE));
        OptionSchema off = new OptionSchema("enabled", "general", "General", false, OptionSchema.Kind.BOOL,
            "Enabled", "", "true", "false", "", "", 0, List.of(), List.of());
        AbstractWidget toggle = (AbstractWidget) new ToggleRow(host, "demo", off).widgets().get(0);

        assertEquals("OFF", toggle.getMessage().getString());
        assertEquals(0xA0A0A0, toggle.getMessage().getStyle().getColor().getValue());
        assertEquals("Enabled: OFF button", EnglishScreen.title(toggle));
    }

    @Test
    void theResetButtonShowsOnlyOnceTheValueLeavesItsDefault() {
        TestHost host = new TestHost(ScreenModel.awaitingServer(List.of(), OFFLINE, OFFLINE));

        assertFalse(resetOf(new ChoiceRow(host, "demo", SEND_MODE)).isShown());
        ViewButton reset = resetOf(new ChoiceRow(host, "demo", SEND_MODE.withCurrent("one_by_one")));
        assertTrue(reset.isShown());
        assertEquals("Back to Grouped", EnglishScreen.hint(reset));
    }

    @Test
    void aChoicePickedEqualToTheCurrentOneSendsNothing() {
        List<String> sent = new ArrayList<>();
        SettingEditor editor = (modId, key, text, done) -> sent.add(text);
        TestHost host = new TestHost(ScreenModel.awaitingServer(List.of(), editor, editor));
        ChoiceRow row = new ChoiceRow(host, "demo", SEND_MODE);
        ((ViewButton) row.widgets().get(0)).press();

        host.popup.orElseThrow().keyPressed(KeyPress.of(InputConstants.KEY_RETURN));

        assertEquals(List.of(), sent);
    }

    @Test
    void aReopenedPopupKeepsItsHighlightAndReadsTheNewValue() {
        List<String> sent = new ArrayList<>();
        SettingEditor editor = (modId, key, text, done) -> sent.add(text);
        TestHost host = new TestHost(ScreenModel.awaitingServer(List.of(), editor, editor));
        ((ViewButton) new ChoiceRow(host, "demo", SEND_MODE).widgets().get(0)).press();
        Popup before = host.popup.orElseThrow();
        before.keyPressed(KeyPress.of(InputConstants.KEY_DOWN));

        Popup after = new ChoiceRow(host, "demo", SEND_MODE.withCurrent("one_by_one")).reopen(before).orElseThrow();
        after.keyPressed(KeyPress.of(InputConstants.KEY_RETURN));

        assertEquals(List.of(), sent);
    }

    @Test
    void theChoiceAndResetButtonsNameTheirSetting() {
        TestHost host = new TestHost(ScreenModel.awaitingServer(List.of(), OFFLINE, OFFLINE));
        ChoiceRow row = new ChoiceRow(host, "demo", SEND_MODE.withCurrent("one_by_one"));

        assertEquals("Send mode: One by one button", EnglishScreen.title((Button) row.widgets().get(0)));
        assertEquals("Send mode: Back to Grouped button",
            EnglishScreen.title((Button) row.widgets().get(row.widgets().size() - 1)));
    }

    private static ViewButton resetOf(ChoiceRow row) {
        return (ViewButton) row.widgets().get(row.widgets().size() - 1);
    }
}
