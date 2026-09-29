package oas.dreyka.oascore.client.screen.widget;

import java.util.Optional;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class PopupLayer {
    private Optional<ChoicePopup> open = Optional.empty();

    public void open(ChoicePopup popup) {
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

    public boolean click(double mouseX, double mouseY) {
        Optional<ChoicePopup> clicked = open;
        close();
        clicked.ifPresent(popup -> popup.click(mouseX, mouseY));
        return clicked.isPresent();
    }

    public void extract(GuiGraphicsExtractor graphics, Font font, int mouseX, int mouseY) {
        open.ifPresent(popup -> popup.extract(graphics, font, mouseX, mouseY));
    }
}
