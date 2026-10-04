package oas.dreyka.oascore.client.screen.widget;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;

public interface Popup {
    String modId();

    String key();

    void fit(int screenHeight);

    void render(GuiGraphicsExtractor graphics, Font font, int mouseX, int mouseY);

    /** Returns whether the click landed on the popup; a click elsewhere closes it. */
    boolean mouseClicked(double mouseX, double mouseY);

    boolean mouseScrolled(double mouseX, double mouseY, double amount);

    boolean keyPressed(KeyEvent event);

    boolean charTyped(CharacterEvent event);

    boolean isClosed();

    void close();
}
