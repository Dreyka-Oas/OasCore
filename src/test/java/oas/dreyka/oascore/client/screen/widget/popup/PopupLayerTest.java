package oas.dreyka.oascore.client.screen.widget.popup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.server.Bootstrap;
import oas.dreyka.oascore.client.view.Canvas;
import oas.dreyka.oascore.client.view.KeyPress;
import oas.dreyka.oascore.client.view.Typed;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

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

        assertTrue(layer.keyPressed(key(InputConstants.KEY_DOWN)));
        layer.keyPressed(key(InputConstants.KEY_DOWN));
        layer.keyPressed(key(InputConstants.KEY_DOWN));
        layer.keyPressed(key(InputConstants.KEY_UP));
        layer.keyPressed(key(InputConstants.KEY_RETURN));

        assertEquals(List.of(1), picked);
        assertFalse(layer.isOpen());
    }

    @Test
    void escapeAndTabCloseWithoutPicking() {
        layer.open(popup(1), 240);
        assertTrue(layer.keyPressed(key(InputConstants.KEY_ESCAPE)));
        assertFalse(layer.isOpen());

        layer.open(popup(1), 240);
        assertTrue(layer.keyPressed(key(InputConstants.KEY_TAB)));
        assertFalse(layer.isOpen());
        assertEquals(List.of(), picked);
    }

    @Test
    void aClickInsideKeepsThePopupAndAClickOutsideClosesIt() {
        Panel panel = new Panel();
        layer.open(panel, 240);

        assertTrue(layer.click(5, 5));
        assertTrue(layer.isOpen());

        assertTrue(layer.click(500, 5));
        assertFalse(layer.isOpen());
        assertTrue(panel.closed);
    }

    @Test
    void typedCharactersReachThePopup() {
        Panel panel = new Panel();
        layer.open(panel, 240);

        assertTrue(layer.charTyped(new Typed('a', 0)));
        assertTrue(layer.charTyped(new Typed('b', 0)));

        assertEquals("ab", panel.typed.toString());
        assertFalse(new PopupLayer().charTyped(new Typed('a', 0)));
    }

    @Test
    void aPopupThatClosesItselfLeavesTheLayer() {
        layer.open(popup(0), 240);

        layer.click(10, popupRowY(0));

        assertFalse(layer.isOpen());
        assertEquals(List.of(0), picked);
    }

    @Test
    void refreshKeepsThePopupItsRowStillOffersAndClosesTheOthers() {
        Panel kept = new Panel();
        layer.open(new Panel(), 240);
        layer.refresh(old -> Optional.of(kept), 240);
        layer.charTyped(new Typed('x', 0));
        assertEquals("x", kept.typed.toString());

        layer.refresh(old -> Optional.empty(), 240);
        assertFalse(layer.isOpen());
        assertTrue(kept.closed);
    }

    @Test
    void aRefreshThatKeepsTheSamePopupLeavesItOpen() {
        Panel panel = new Panel();
        layer.open(panel, 240);

        layer.refresh(Optional::of, 240);

        assertTrue(layer.isOpen());
        assertFalse(panel.closed);
        layer.open(panel, 240);
        assertFalse(panel.closed);
    }

    @Test
    void keysGoPastAClosedLayer() {
        assertFalse(layer.keyPressed(key(InputConstants.KEY_DOWN)));
    }

    private ChoicePopup popup(int selected) {
        Button anchor = Button.builder(Component.empty(), pressed -> {
        }).size(140, 20).build();
        List<Component> names = List.of(Component.literal("One"), Component.literal("Two"), Component.literal("Three"));
        return new ChoicePopup("demo", "sendMode", anchor, names, selected, picked::add);
    }

    private static int popupRowY(int index) {
        return 20 + index * ChoiceWindow.ITEM_HEIGHT + 5;
    }

    private static final class Panel implements Popup {
        private final StringBuilder typed = new StringBuilder();
        private boolean closed;

        @Override
        public String modId() {
            return "demo";
        }

        @Override
        public String key() {
            return "bannedWords";
        }

        @Override
        public void fit(int screenHeight) {
        }

        @Override
        public void render(Canvas canvas, Font font, int mouseX, int mouseY) {
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY) {
            return mouseX < 100;
        }

        @Override
        public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
            return mouseX < 100;
        }

        @Override
        public boolean keyPressed(KeyPress key) {
            return true;
        }

        @Override
        public boolean charTyped(Typed typedKey) {
            typed.append(Character.toString(typedKey.codepoint()));
            return true;
        }

        @Override
        public boolean isClosed() {
            return closed;
        }

        @Override
        public void close() {
            closed = true;
        }
    }

    private static KeyPress key(int key) {
        return KeyPress.of(key);
    }
}
