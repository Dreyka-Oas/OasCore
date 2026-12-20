package oas.dreyka.oascore.client.view;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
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
        mouseClicked(Inputs.event(click), click.doubled());
    }

    public boolean press(KeyPress key) {
        return keyPressed(Inputs.event(key));
    }

    public boolean type(Typed typed) {
        return charTyped(new CharacterEvent(typed.codepoint(), typed.modifiers()));
    }

    public void cursorToStart() {
        moveCursorToStart(false);
    }

    public void selectAll() {
        moveCursorToEnd(false);
        setHighlightPos(0);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        return takesKey(Inputs.of(event)) || super.keyPressed(event);
    }
}
