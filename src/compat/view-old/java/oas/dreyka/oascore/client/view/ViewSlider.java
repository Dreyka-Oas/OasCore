package oas.dreyka.oascore.client.view;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

/** A slider of the game, with what it lacks: double click, end of a drag, keys. */
public abstract class ViewSlider extends AbstractSliderButton {
    protected ViewSlider(int width, int height) {
        super(0, 0, width, height, Component.empty(), 0);
    }

    protected abstract void beforeDraw();

    /** True when the click must not move the slider. */
    protected abstract boolean takesClick(boolean doubled);

    protected abstract void clickEnded();

    protected abstract boolean takesKey(KeyPress key);

    protected abstract boolean takesKeyUp(KeyPress key);

    public void click(Click click) {
        if (!takesClick(click.doubled())) {
            super.onClick(click.x(), click.y());
        }
    }

    public boolean press(KeyPress key) {
        return keyPressed(key.key(), key.scancode(), key.modifiers());
    }

    public boolean letGo(KeyPress key) {
        return keyReleased(key.key(), key.scancode(), key.modifiers());
    }

    @Override
    public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        beforeDraw();
        super.renderWidget(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        if (!takesClick(OldClicks.doubled())) {
            super.onClick(mouseX, mouseY);
        }
    }

    @Override
    public void onRelease(double mouseX, double mouseY) {
        super.onRelease(mouseX, mouseY);
        clickEnded();
    }

    @Override
    public boolean keyPressed(int key, int scancode, int modifiers) {
        return takesKey(new KeyPress(key, scancode, modifiers)) || super.keyPressed(key, scancode, modifiers);
    }

    @Override
    public boolean keyReleased(int key, int scancode, int modifiers) {
        return takesKeyUp(new KeyPress(key, scancode, modifiers)) || super.keyReleased(key, scancode, modifiers);
    }
}
