package oas.dreyka.oascore.client.screen.widget;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.lwjgl.glfw.GLFW;

class NumberSliderTest {
    private final List<String> sent = new ArrayList<>();
    private final NumberSlider slider =
        new NumberSlider(new SliderScale(8, 256, 0), 90, text -> {
        }, sent::add);

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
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
        slider.keyPressed(key(GLFW.GLFW_KEY_ENTER));

        slider.keyPressed(key(GLFW.GLFW_KEY_RIGHT));
        slider.keyPressed(key(GLFW.GLFW_KEY_RIGHT));
        assertEquals(List.of(), sent);

        slider.keyReleased(key(GLFW.GLFW_KEY_RIGHT));
        slider.release();
        assertEquals(1, sent.size());
        assertNotEquals("48", sent.getFirst());
    }

    private static KeyEvent key(int key) {
        return new KeyEvent(key, 0, 0);
    }
}
