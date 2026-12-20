package oas.dreyka.oascore.client.view;

import com.mojang.blaze3d.platform.InputConstants;

/** A key going down or up, with the names the game gives to groups of keys. */
public record KeyPress(int key, int scancode, int modifiers) {
    public static KeyPress of(int key) {
        return new KeyPress(key, 0, 0);
    }

    public boolean isConfirmation() {
        return key == InputConstants.KEY_RETURN || key == InputConstants.KEY_NUMPADENTER;
    }

    public boolean isSelection() {
        return isConfirmation() || key == InputConstants.KEY_SPACE;
    }

    public boolean isEscape() {
        return key == InputConstants.KEY_ESCAPE;
    }

    public boolean isCycleFocus() {
        return key == InputConstants.KEY_TAB;
    }

    public boolean isUp() {
        return key == InputConstants.KEY_UP;
    }

    public boolean isDown() {
        return key == InputConstants.KEY_DOWN;
    }

    public boolean isLeft() {
        return key == InputConstants.KEY_LEFT;
    }

    public boolean isRight() {
        return key == InputConstants.KEY_RIGHT;
    }
}
