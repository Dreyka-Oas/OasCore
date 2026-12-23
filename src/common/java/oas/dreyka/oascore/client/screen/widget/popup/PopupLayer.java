package oas.dreyka.oascore.client.screen.widget.popup;

import java.util.Optional;
import java.util.function.Function;
import net.minecraft.client.gui.Font;
import oas.dreyka.oascore.client.screen.widget.popup.bar.BarDrag;
import oas.dreyka.oascore.client.view.Canvas;
import oas.dreyka.oascore.client.view.KeyPress;
import oas.dreyka.oascore.client.view.Typed;

/** Holds the open popup and hands it the mouse and the keyboard first. */
public final class PopupLayer {
    private final BarDrag hand = new BarDrag();
    private Optional<Popup> open = Optional.empty();

    public void open(Popup popup, int screenHeight) {
        if (open.filter(current -> current != popup).isPresent()) {
            close();
        }
        popup.fit(screenHeight);
        open = Optional.of(popup);
    }

    public Optional<Popup> current() {
        return open;
    }

    public boolean isOpen() {
        return open.isPresent();
    }

    public boolean close() {
        boolean wasOpen = open.isPresent();
        hand.release();
        open.ifPresent(Popup::close);
        open = Optional.empty();
        return wasOpen;
    }

    public void refresh(Function<Popup, Optional<Popup>> reopen, int screenHeight) {
        Optional<Popup> next = open.flatMap(reopen);
        if (next.isEmpty()) {
            close();
            return;
        }
        open(next.get(), screenHeight);
    }

    public boolean scroll(double mouseX, double mouseY, double amount) {
        if (open.isEmpty()) {
            return false;
        }
        if (!open.get().mouseScrolled(mouseX, mouseY, amount)) {
            close();
        }
        return true;
    }

    public boolean click(double mouseX, double mouseY) {
        if (open.isEmpty()) {
            return false;
        }
        if (open.flatMap(Popup::bar).filter(bar -> hand.press(mouseX, mouseY, bar)).isPresent()) {
            return true;
        }
        if (!open.get().mouseClicked(mouseX, mouseY)) {
            close();
        }
        dropClosed();
        return true;
    }

    public boolean drag(double mouseY) {
        return open.flatMap(Popup::bar).filter(bar -> hand.drag(mouseY, bar)).isPresent();
    }

    public boolean release() {
        return hand.release();
    }

    public boolean keyPressed(KeyPress key) {
        if (open.isEmpty()) {
            return false;
        }
        if (key.isEscape() || !open.get().keyPressed(key) && key.isCycleFocus()) {
            close();
            return true;
        }
        dropClosed();
        return true;
    }

    public boolean charTyped(Typed typed) {
        open.ifPresent(popup -> popup.charTyped(typed));
        return open.isPresent();
    }

    public void extract(Canvas canvas, Font font, int mouseX, int mouseY) {
        open.ifPresent(popup -> popup.render(canvas, font, mouseX, mouseY));
    }

    private void dropClosed() {
        if (open.filter(Popup::isClosed).isPresent()) {
            open = Optional.empty();
        }
    }
}
