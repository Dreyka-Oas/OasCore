package oas.dreyka.oascore.client.screen.widget.popup;

import net.minecraft.client.gui.Font;
import oas.dreyka.oascore.client.view.Canvas;
import oas.dreyka.oascore.client.view.KeyPress;
import oas.dreyka.oascore.client.view.Typed;

/** A popup that only keeps what it was typed and whether it was closed. */
final class TestPanel implements Popup {
    final StringBuilder typed = new StringBuilder();
    boolean closed;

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
