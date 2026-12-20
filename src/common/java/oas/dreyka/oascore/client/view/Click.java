package oas.dreyka.oascore.client.view;

import com.mojang.blaze3d.platform.InputConstants;

/** A mouse button going down. */
public record Click(double x, double y, int button, int modifiers, boolean doubled) {
    public static Click left(double x, double y) {
        return new Click(x, y, InputConstants.MOUSE_BUTTON_LEFT, 0, false);
    }

    public boolean isLeft() {
        return button == InputConstants.MOUSE_BUTTON_LEFT;
    }
}
