package oas.dreyka.oascore.client.screen.widget;

import java.util.Optional;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;

public final class PopupLayer {
    private Optional<ChoicePopup> open = Optional.empty();

    public void open(ChoicePopup popup, int screenHeight) {
        popup.fit(screenHeight);
        open = Optional.of(popup);
    }

    public boolean isOpen() {
        return open.isPresent();
    }

    public boolean close() {
        boolean wasOpen = open.isPresent();
        open = Optional.empty();
        return wasOpen;
    }

    public boolean scroll(double mouseX, double mouseY, double amount) {
        if (open.filter(popup -> popup.contains(mouseX, mouseY)).isPresent()) {
            open.get().move(amount > 0 ? -1 : 1);
            return true;
        }
        return close();
    }

    public boolean click(double mouseX, double mouseY) {
        Optional<ChoicePopup> clicked = open;
        close();
        clicked.ifPresent(popup -> popup.click(mouseX, mouseY));
        return clicked.isPresent();
    }

    public boolean keyPressed(KeyEvent event) {
        if (open.isEmpty()) {
            return false;
        }
        ChoicePopup popup = open.get();
        if (event.isEscape() || event.isCycleFocus()) {
            close();
        } else if (event.isSelection()) {
            close();
            popup.pickHighlighted();
        } else if (event.isUp() || event.isDown()) {
            popup.move(event.isDown() ? 1 : -1);
        }
        return true;
    }

    public void extract(GuiGraphicsExtractor graphics, Font font, int mouseX, int mouseY) {
        open.ifPresent(popup -> popup.extract(graphics, font, mouseX, mouseY));
    }
}
