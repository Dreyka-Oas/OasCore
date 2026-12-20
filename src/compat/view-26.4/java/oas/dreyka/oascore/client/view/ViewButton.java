package oas.dreyka.oascore.client.view;

import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** A button of the game whose face is drawn by this mod. */
public abstract class ViewButton extends Button {
    private final Runnable action;

    protected ViewButton(int width, int height, Component message, Runnable action, Supplier<Component> narration) {
        super(0, 0, width, height, message, pressed -> action.run(), name -> wrapDefaultNarrationMessage(narration.get()));
        this.action = action;
    }

    protected abstract void paint(Canvas canvas, int mouseX, int mouseY);

    public void press() {
        action.run();
    }

    public boolean isLit() {
        return isHighlighted();
    }

    public boolean isShown() {
        return isVisible();
    }

    public void setShown(boolean shown) {
        setVisible(shown);
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics) {
        paint(new Canvas(graphics), graphics.mouseX(), graphics.mouseY());
    }
}
