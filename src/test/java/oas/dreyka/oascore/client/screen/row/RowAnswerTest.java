package oas.dreyka.oascore.client.screen.row;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.CommonComponents;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.client.screen.EnglishScreen;
import oas.dreyka.oascore.client.screen.model.ScreenModel;
import oas.dreyka.oascore.client.screen.row.control.SliderRow;
import oas.dreyka.oascore.client.screen.row.control.ToggleRow;
import oas.dreyka.oascore.client.screen.widget.CommitBox;
import oas.dreyka.oascore.client.sync.SettingEditor;
import oas.dreyka.oascore.client.view.KeyPress;
import oas.dreyka.oascore.client.view.ViewButton;
import oas.dreyka.oascore.client.view.ViewSlider;
import oas.dreyka.oascore.config.EditOutcome;
import oas.dreyka.oascore.config.sync.payload.schema.ModSchema;
import oas.dreyka.oascore.config.sync.payload.schema.OptionSchema;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Checks what a row shows after each answer of the server. */
class RowAnswerTest {
    private static final OptionSchema SLEEP_DISTANCE = new OptionSchema("sleepDistance", "general", "General", false,
        OptionSchema.Kind.INTEGER, "Sleep distance", "", "48", "48", "8", "256", 0, List.of(), List.of());
    private static final OptionSchema ENABLED = new OptionSchema("enabled", "general", "General", false,
        OptionSchema.Kind.BOOL, "Enabled", "", "false", "false", "", "", 0, List.of(), List.of());

    private final List<String> sent = new ArrayList<>();

    @BeforeAll
    static void bootstrap() {
        EnglishScreen.load();
    }

    @Test
    void aValueAppliedButNotSavedBecomesTheRowsValue() {
        ScreenModel model = model(SLEEP_DISTANCE, refusing("100", Refusal.Reason.NOT_SAVED));
        SliderRow row = new SliderRow(new TestHost(model), "demo", SLEEP_DISTANCE);

        type(row.valueBox().orElseThrow(), "100");

        assertEquals("100", row.option().currentText());
        assertEquals("100", model.options("demo").get(0).currentText());
        assertTrue(((ViewButton) row.widgets().get(row.widgets().size() - 1)).isShown());
    }

    @Test
    void aRefusedToggleShowsTheValueTheServerAnswered() {
        ToggleRow row = new ToggleRow(new TestHost(model(ENABLED, refusing("true", Refusal.Reason.NOT_SAVED))), "demo",
            ENABLED);
        ViewButton toggle = (ViewButton) row.widgets().get(0);

        toggle.press();

        assertEquals(CommonComponents.OPTION_ON, toggle.getMessage());
    }

    @Test
    void enterSendsARefusedTextAgain() {
        SliderRow row = new SliderRow(new TestHost(model(SLEEP_DISTANCE, refusing("48", Refusal.Reason.OUT_OF_BOUNDS))),
            "demo", SLEEP_DISTANCE);
        CommitBox box = row.valueBox().orElseThrow();

        type(box, "999");
        box.press(KeyPress.of(InputConstants.KEY_RETURN));

        assertEquals(List.of("999", "999"), sent);
    }

    @Test
    void aRefusedSliderGoesBackToTheValueTheServerKept() {
        SliderRow row = new SliderRow(new TestHost(model(SLEEP_DISTANCE, refusing("48", Refusal.Reason.NOT_ALLOWED))),
            "demo", SLEEP_DISTANCE);
        ViewSlider slider = (ViewSlider) row.widgets().get(0);
        slider.press(KeyPress.of(InputConstants.KEY_SPACE));
        slider.press(KeyPress.of(InputConstants.KEY_RIGHT));

        slider.letGo(KeyPress.of(InputConstants.KEY_RIGHT));

        assertEquals(1, sent.size());
        assertEquals("48", slider.getMessage().getString());
        assertEquals(0xFF5555, slider.getMessage().getStyle().getColor().getValue());
    }

    @Test
    void aResetFromTheKeyboardHandsTheFocusBackToTheControl() {
        OptionSchema changed = ENABLED.withCurrent("true");
        ToggleRow row = new ToggleRow(new TestHost(model(changed,
            (modId, key, text, done) -> done.accept(EditOutcome.accepted(text)))), "demo", changed);
        AbstractWidget reset = (AbstractWidget) row.widgets().get(row.widgets().size() - 1);
        row.focus(reset);

        ((ViewButton) reset).press();

        assertTrue(row.hasFocus(row.widgets().get(0)));
    }

    private ScreenModel model(OptionSchema option, SettingEditor editor) {
        return ScreenModel.local(List.of(new ModSchema("demo", "Demo", List.of(option))), List.of(), editor, editor);
    }

    private SettingEditor refusing(String current, Refusal.Reason reason) {
        return (modId, key, text, done) -> {
            sent.add(text);
            done.accept(EditOutcome.refused(current, Refusal.of(reason)));
        };
    }

    private static void type(CommitBox box, String text) {
        box.setValue(text);
        box.press(KeyPress.of(InputConstants.KEY_RETURN));
    }
}
