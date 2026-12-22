package oas.dreyka.oascore.client.screen.widget;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.EnglishScreen;
import oas.dreyka.oascore.client.view.Click;
import oas.dreyka.oascore.client.view.KeyPress;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Checks when a slider sends its value, by mouse and by keyboard. */
class NumberSliderTest {
    private final List<String> sent = new ArrayList<>();
    private int exactEntries;
    private long now = 1000;
    private final NumberSlider slider = new NumberSlider(Component.literal("Sleep distance"), new SliderScale(8, 256, 0),
        90, new SliderActions(sent::add, () -> exactEntries++, () -> now));

    @BeforeAll
    static void bootstrap() {
        EnglishScreen.load();
    }

    @Test
    void aSliderReleasedOnItsValueSendsNothing() {
        slider.showText("48");

        slider.release();

        assertEquals(List.of(), sent);
    }

    @Test
    void anArrowKeySendsOnceWhenReleased() {
        slider.showText("48");
        slider.press(KeyPress.of(InputConstants.KEY_SPACE));

        slider.press(KeyPress.of(InputConstants.KEY_RIGHT));
        slider.press(KeyPress.of(InputConstants.KEY_RIGHT));
        assertEquals(List.of(), sent);

        slider.letGo(KeyPress.of(InputConstants.KEY_RIGHT));
        assertEquals(1, sent.size());
        assertNotEquals("48", sent.get(0));
    }

    @Test
    void theValueIsWrittenInsideTheSlider() {
        slider.showText("48");
        assertEquals("48", slider.getMessage().getString());

        slider.press(KeyPress.of(InputConstants.KEY_SPACE));
        slider.press(KeyPress.of(InputConstants.KEY_LEFT));

        assertNotEquals("48", slider.getMessage().getString());
    }

    @Test
    void enterAndADoubleClickAskForExactEntry() {
        slider.showText("48");

        slider.press(KeyPress.of(InputConstants.KEY_RETURN));
        slider.click(click(45, false));
        assertEquals(1, exactEntries);

        slider.click(click(45, true));
        assertEquals(2, exactEntries);
    }

    @Test
    void aClickSendsOnceTheDoubleClickWindowHasPassed() {
        slider.showText("48");

        slider.click(click(80, false));
        slider.releaseMouse();
        slider.sendDue();
        assertEquals(List.of(), sent);

        now += NumberSlider.DOUBLE_CLICK_MILLIS + 1;
        slider.sendDue();
        assertEquals(1, sent.size());
        assertNotEquals("48", sent.get(0));
    }

    @Test
    void flushSendsAReleaseStillInsideTheDoubleClickWindow() {
        slider.showText("48");
        slider.click(click(80, false));
        slider.releaseMouse();

        slider.flush();
        slider.flush();

        assertEquals(1, sent.size());
        assertNotEquals("48", sent.get(0));
    }

    @Test
    void aDoubleClickPutsTheStoredValueBackAndSendsNothing() {
        slider.showText("48");

        slider.click(click(80, false));
        slider.releaseMouse();
        now += 100;
        slider.click(click(80, true));
        slider.releaseMouse();
        now += NumberSlider.DOUBLE_CLICK_MILLIS + 1;
        slider.sendDue();

        assertEquals(List.of(), sent);
        assertEquals("48", slider.getMessage().getString());
        assertEquals(1, exactEntries);
    }

    @Test
    void aRefusedValueSnapsBackInRedUntilTheNextChange() {
        slider.showText("48");
        slider.press(KeyPress.of(InputConstants.KEY_SPACE));
        slider.press(KeyPress.of(InputConstants.KEY_RIGHT));
        slider.letGo(KeyPress.of(InputConstants.KEY_RIGHT));

        slider.refuse("48");

        assertEquals("48", slider.getMessage().getString());
        assertEquals(0xFF5555, slider.getMessage().getStyle().getColor().getValue());

        slider.press(KeyPress.of(InputConstants.KEY_RIGHT));
        assertEquals(null, slider.getMessage().getStyle().getColor());
    }

    @Test
    void theNarratorNamesTheSettingAndItsValue() {
        slider.showText("48");

        assertEquals("Sleep distance: 48 slider", EnglishScreen.title(slider));
    }

    private Click click(int offset, boolean doubled) {
        return new Click(slider.getX() + offset, slider.getY() + 10, 0, 0, doubled);
    }
}
