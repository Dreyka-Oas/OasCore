package oas.dreyka.oascore.client.view;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

/** A text box of the game, driven with the same calls in every version. */
public class ViewBox extends EditBox {
    public ViewBox(Font font, int width, int height, Component name) {
        super(font, 0, 0, width, height, name);
    }

    /** True when the key must not reach the text. */
    protected boolean takesKey(KeyPress key) {
        return false;
    }

    public void click(Click click) {
        mouseClicked(click.x(), click.y(), click.button());
    }

    public boolean press(KeyPress key) {
        return keyPressed(key.key(), key.scancode(), key.modifiers());
    }

    public boolean type(Typed typed) {
        boolean handled = false;
        for (char letter : Character.toChars(typed.codepoint())) {
            handled |= charTyped(letter, typed.modifiers());
        }
        return handled;
    }

    public void cursorToStart() {
        moveCursorToStart(false);
    }

    public void selectAll() {
        moveCursorToEnd(false);
        setHighlightPos(0);
    }

    @Override
    public boolean keyPressed(int key, int scancode, int modifiers) {
        return takesKey(new KeyPress(key, scancode, modifiers)) || super.keyPressed(key, scancode, modifiers);
    }
}
