package oas.dreyka.oascore.client.screen.widget;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.lwjgl.glfw.GLFW;

class PopupLayerTest {
    private final List<Integer> picked = new ArrayList<>();
    private final PopupLayer layer = new PopupLayer();

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void arrowsMoveThroughTheChoicesAndEnterPicks() {
        layer.open(popup(0), 240);

        assertTrue(layer.keyPressed(key(GLFW.GLFW_KEY_DOWN)));
        layer.keyPressed(key(GLFW.GLFW_KEY_DOWN));
        layer.keyPressed(key(GLFW.GLFW_KEY_DOWN));
        layer.keyPressed(key(GLFW.GLFW_KEY_UP));
        layer.keyPressed(key(GLFW.GLFW_KEY_ENTER));

        assertEquals(List.of(1), picked);
        assertFalse(layer.isOpen());
    }

    @Test
    void escapeAndTabCloseWithoutPicking() {
        layer.open(popup(1), 240);
        assertTrue(layer.keyPressed(key(GLFW.GLFW_KEY_ESCAPE)));
        assertFalse(layer.isOpen());

        layer.open(popup(1), 240);
        assertTrue(layer.keyPressed(key(GLFW.GLFW_KEY_TAB)));
        assertFalse(layer.isOpen());
        assertEquals(List.of(), picked);
    }

    @Test
    void keysGoPastAClosedLayer() {
        assertFalse(layer.keyPressed(key(GLFW.GLFW_KEY_DOWN)));
    }

    private ChoicePopup popup(int selected) {
        Button anchor = Button.builder(Component.empty(), pressed -> {
        }).size(140, 20).build();
        List<Component> names = List.of(Component.literal("One"), Component.literal("Two"), Component.literal("Three"));
        return new ChoicePopup(anchor, names, selected, picked::add);
    }

    private static KeyEvent key(int key) {
        return new KeyEvent(key, 0, 0);
    }
}
