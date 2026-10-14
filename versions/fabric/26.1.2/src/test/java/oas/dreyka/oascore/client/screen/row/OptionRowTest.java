package oas.dreyka.oascore.client.screen.row;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarrationThunk;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import oas.dreyka.oascore.client.screen.EnglishScreen;
import oas.dreyka.oascore.client.screen.model.ScreenModel;
import oas.dreyka.oascore.client.screen.row.control.ChoiceRow;
import oas.dreyka.oascore.client.screen.row.control.ToggleRow;
import oas.dreyka.oascore.client.screen.widget.popup.Popup;
import oas.dreyka.oascore.client.sync.RemoteEditor;
import oas.dreyka.oascore.client.sync.SettingEditor;
import oas.dreyka.oascore.config.sync.payload.EditRulePayload;
import oas.dreyka.oascore.config.sync.payload.OptionSchema;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.lwjgl.glfw.GLFW;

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
        CycleButton<?> toggle = (CycleButton<?>) row.children().getFirst();

        toggle.onPress(new KeyEvent(GLFW.GLFW_KEY_ENTER, 0, 0));

        TranslatableContents line = (TranslatableContents) host.refusal.orElseThrow().getContents();
        assertEquals("oascore.refusal.line", line.getKey());
        Component reason = (Component) line.getArgs()[2];
        assertEquals("oascore.screen.not_sent", ((TranslatableContents) reason.getContents()).getKey());
        assertEquals(true, toggle.getValue());
    }

    @Test
    void theToggleReadsOnInWhiteAndOffInGrey() {
        TestHost host = new TestHost(ScreenModel.awaitingServer(List.of(), OFFLINE, OFFLINE));
        OptionSchema off = new OptionSchema("enabled", "general", "General", false, OptionSchema.Kind.BOOL,
            "Enabled", "", "true", "false", "", "", 0, List.of(), List.of());
        AbstractWidget toggle = (AbstractWidget) new ToggleRow(host, "demo", off).children().getFirst();

        assertEquals("OFF", toggle.getMessage().getString());
        assertEquals(0xA0A0A0, toggle.getMessage().getStyle().getColor().getValue());
        assertEquals("Enabled: OFF button", EnglishScreen.title(toggle));
    }

    @Test
    void theResetButtonShowsOnlyOnceTheValueLeavesItsDefault() {
        TestHost host = new TestHost(ScreenModel.awaitingServer(List.of(), OFFLINE, OFFLINE));

        assertFalse(((Button) new ChoiceRow(host, "demo", SEND_MODE).children().getLast()).visible);
        Button reset = (Button) new ChoiceRow(host, "demo", SEND_MODE.withCurrent("one_by_one")).children().getLast();
        assertTrue(reset.visible);
        StringBuilder tooltip = new StringBuilder();
        reset.updateNarration(new NarrationElementOutput() {
            @Override
            public void add(NarratedElementType type, NarrationThunk<?> thunk) {
                if (type == NarratedElementType.HINT) {
                    thunk.getText(tooltip::append);
                }
            }

            @Override
            public NarrationElementOutput nest() {
                return this;
            }
        });
        assertEquals("Back to Grouped", tooltip.toString());
    }

    @Test
    void aChoicePickedEqualToTheCurrentOneSendsNothing() {
        List<String> sent = new ArrayList<>();
        SettingEditor editor = (modId, key, text, done) -> sent.add(text);
        TestHost host = new TestHost(ScreenModel.awaitingServer(List.of(), editor, editor));
        ChoiceRow row = new ChoiceRow(host, "demo", SEND_MODE);
        ((Button) row.children().getFirst()).onPress(new KeyEvent(GLFW.GLFW_KEY_ENTER, 0, 0));

        host.popup.orElseThrow().keyPressed(new KeyEvent(GLFW.GLFW_KEY_ENTER, 0, 0));

        assertEquals(List.of(), sent);
    }

    @Test
    void aReopenedPopupKeepsItsHighlightAndReadsTheNewValue() {
        List<String> sent = new ArrayList<>();
        SettingEditor editor = (modId, key, text, done) -> sent.add(text);
        TestHost host = new TestHost(ScreenModel.awaitingServer(List.of(), editor, editor));
        ((Button) new ChoiceRow(host, "demo", SEND_MODE).children().getFirst()).onPress(new KeyEvent(GLFW.GLFW_KEY_ENTER, 0, 0));
        Popup before = host.popup.orElseThrow();
        before.keyPressed(new KeyEvent(GLFW.GLFW_KEY_DOWN, 0, 0));

        Popup after = new ChoiceRow(host, "demo", SEND_MODE.withCurrent("one_by_one")).reopen(before).orElseThrow();
        after.keyPressed(new KeyEvent(GLFW.GLFW_KEY_ENTER, 0, 0));

        assertEquals(List.of(), sent);
    }

    @Test
    void theChoiceAndResetButtonsNameTheirSetting() {
        TestHost host = new TestHost(ScreenModel.awaitingServer(List.of(), OFFLINE, OFFLINE));
        ChoiceRow row = new ChoiceRow(host, "demo", SEND_MODE.withCurrent("one_by_one"));

        assertEquals("Send mode: One by one button", EnglishScreen.title((Button) row.children().getFirst()));
        assertEquals("Send mode: Back to Grouped button",
            EnglishScreen.title((Button) row.children().getLast()));
    }
}
