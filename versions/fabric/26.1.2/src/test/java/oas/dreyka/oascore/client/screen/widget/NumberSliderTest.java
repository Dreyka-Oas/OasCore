package oas.dreyka.oascore.client.screen.widget;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.EnglishScreen;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.lwjgl.glfw.GLFW;

class NumberSliderTest {
    private final List<String> sent = new ArrayList<>();
    private int exactEntries;
    private final NumberSlider slider = new NumberSlider(Component.literal("Sleep distance"), new SliderScale(8, 256, 0),
        90, sent::add, () -> exactEntries++);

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
        slider.keyPressed(key(GLFW.GLFW_KEY_SPACE));

        slider.keyPressed(key(GLFW.GLFW_KEY_RIGHT));
        slider.keyPressed(key(GLFW.GLFW_KEY_RIGHT));
        assertEquals(List.of(), sent);

        slider.keyReleased(key(GLFW.GLFW_KEY_RIGHT));
        assertEquals(1, sent.size());
        assertNotEquals("48", sent.getFirst());
    }

    @Test
    void theValueIsWrittenInsideTheSlider() {
        slider.showText("48");
        assertEquals("48", slider.getMessage().getString());

        slider.keyPressed(key(GLFW.GLFW_KEY_SPACE));
        slider.keyPressed(key(GLFW.GLFW_KEY_LEFT));

        assertNotEquals("48", slider.getMessage().getString());
    }

    @Test
    void enterAndADoubleClickAskForExactEntry() {
        slider.showText("48");

        slider.keyPressed(key(GLFW.GLFW_KEY_ENTER));
        slider.onClick(new MouseButtonEvent(slider.getX() + 45, slider.getY() + 10, new MouseButtonInfo(0, 0)), false);
        assertEquals(1, exactEntries);

        slider.onClick(new MouseButtonEvent(slider.getX() + 45, slider.getY() + 10, new MouseButtonInfo(0, 0)), true);
        assertEquals(2, exactEntries);
    }

    @Test
    void theNarratorNamesTheSettingAndItsValue() {
        slider.showText("48");

        assertEquals("Sleep distance: 48 slider", EnglishScreen.title(slider));
    }

    private static KeyEvent key(int key) {
        return new KeyEvent(key, 0, 0);
    }
}
