package oas.dreyka.oascore.client.screen.widget.popup;

import java.util.Optional;
import java.util.function.Function;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;

public final class PopupLayer {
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
        if (!open.get().mouseClicked(mouseX, mouseY)) {
            close();
        }
        dropClosed();
        return true;
    }

    public boolean keyPressed(KeyEvent event) {
        if (open.isEmpty()) {
            return false;
        }
        if (event.isEscape() || !open.get().keyPressed(event) && event.isCycleFocus()) {
            close();
            return true;
        }
        dropClosed();
        return true;
    }

    public boolean charTyped(CharacterEvent event) {
        open.ifPresent(popup -> popup.charTyped(event));
        return open.isPresent();
    }

    public void extract(GuiGraphicsExtractor graphics, Font font, int mouseX, int mouseY) {
        open.ifPresent(popup -> popup.render(graphics, font, mouseX, mouseY));
    }

    private void dropClosed() {
        if (open.filter(Popup::isClosed).isPresent()) {
            open = Optional.empty();
        }
    }
}
