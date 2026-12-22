package oas.dreyka.oascore.client.screen.widget.popup;

import net.minecraft.client.gui.Font;
import oas.dreyka.oascore.client.view.Canvas;
import oas.dreyka.oascore.client.view.KeyPress;
import oas.dreyka.oascore.client.view.Typed;

/** A panel above the screen that belongs to one option. */
public interface Popup {
    String modId();

    String key();

    void fit(int screenHeight);

    void render(Canvas canvas, Font font, int mouseX, int mouseY);

    boolean mouseClicked(double mouseX, double mouseY);

    boolean mouseScrolled(double mouseX, double mouseY, double amount);

    boolean keyPressed(KeyPress key);

    boolean charTyped(Typed typed);

    boolean isClosed();

    void close();
}
