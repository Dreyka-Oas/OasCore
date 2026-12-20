package oas.dreyka.oascore.client.view;

import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;

/** Between the input records of the game, from 1.21.9, and those of this mod. */
final class Inputs {
    private Inputs() {
    }

    static Click of(MouseButtonEvent event, boolean doubled) {
        return new Click(event.x(), event.y(), event.button(), event.modifiers(), doubled);
    }

    static KeyPress of(KeyEvent event) {
        return new KeyPress(event.key(), event.keycode(), event.modifiers());
    }

    static MouseButtonEvent event(Click click) {
        return new MouseButtonEvent(click.x(), click.y(), new MouseButtonInfo(click.button(), click.modifiers()));
    }

    static KeyEvent event(KeyPress key) {
        return new KeyEvent(key.key(), key.scancode(), key.modifiers(), false);
    }
}
