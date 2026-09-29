package oas.dreyka.oascore.client.screen.row;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import oas.dreyka.oascore.client.screen.EnglishScreen;
import oas.dreyka.oascore.client.screen.RowHost;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.client.screen.model.ScreenModel;
import oas.dreyka.oascore.client.screen.widget.ChoicePopup;
import oas.dreyka.oascore.client.screen.widget.ToggleSwitch;
import oas.dreyka.oascore.client.sync.SettingEditor;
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
        OptionSchema option = new OptionSchema("enabled", "general", "General", false, OptionSchema.Kind.BOOL,
            "Enabled", "", "true", "true", "", "", 0, List.of(), List.of());
        Host host = new Host(ScreenModel.awaitingServer(List.of(), OFFLINE, OFFLINE));
        ToggleRow row = new ToggleRow(host, "demo", option);
        ToggleSwitch toggle = (ToggleSwitch) row.children().getFirst();

        toggle.onPress(new KeyEvent(GLFW.GLFW_KEY_ENTER, 0, 0));

        TranslatableContents line = (TranslatableContents) host.refusal.orElseThrow().getContents();
        assertEquals("oascore.refusal.line", line.getKey());
        Component reason = (Component) line.getArgs()[2];
        assertEquals("oascore.screen.not_sent", ((TranslatableContents) reason.getContents()).getKey());
        assertEquals(CommonComponents.optionStatus(ScreenTexts.optionName("demo", option), true), toggle.getMessage());
    }

    @Test
    void aChoicePickedEqualToTheCurrentOneSendsNothing() {
        List<String> sent = new ArrayList<>();
        SettingEditor editor = (modId, key, text, done) -> sent.add(text);
        Host host = new Host(ScreenModel.awaitingServer(List.of(), editor, editor));
        ChoiceRow row = new ChoiceRow(host, "demo", SEND_MODE);
        ((Button) row.children().getFirst()).onPress(new KeyEvent(GLFW.GLFW_KEY_ENTER, 0, 0));

        host.popup.orElseThrow().pickHighlighted();

        assertEquals(List.of(), sent);
    }

    @Test
    void theChoiceAndResetButtonsNameTheirSetting() {
        Host host = new Host(ScreenModel.awaitingServer(List.of(), OFFLINE, OFFLINE));
        ChoiceRow row = new ChoiceRow(host, "demo", SEND_MODE.withCurrent("one_by_one"));

        assertEquals("Send mode: One by one button", EnglishScreen.title((Button) row.children().getFirst()));
        assertEquals("Send mode: Back to the default value button",
            EnglishScreen.title((Button) row.children().getLast()));
    }

    private static final class Host implements RowHost {
        private final ScreenModel model;
        private Optional<Component> refusal = Optional.empty();
        private Optional<ChoicePopup> popup = Optional.empty();

        private Host(ScreenModel model) {
            this.model = model;
        }

        @Override
        public ScreenModel model() {
            return model;
        }

        @Override
        public void showRefusal(Component text) {
            refusal = Optional.of(text);
        }

        @Override
        public void clearRefusal() {
            refusal = Optional.empty();
        }

        @Override
        public void openPopup(ChoicePopup popup) {
            this.popup = Optional.of(popup);
        }
    }
}
