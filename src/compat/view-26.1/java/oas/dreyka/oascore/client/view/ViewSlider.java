package oas.dreyka.oascore.client.view;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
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
        onClick(Inputs.event(click), click.doubled());
    }

    public boolean press(KeyPress key) {
        return keyPressed(Inputs.event(key));
    }

    public boolean letGo(KeyPress key) {
        return keyReleased(Inputs.event(key));
    }

    @Override
    public void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        beforeDraw();
        super.extractWidgetRenderState(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubled) {
        if (!takesClick(doubled)) {
            super.onClick(event, doubled);
        }
    }

    @Override
    public void onRelease(MouseButtonEvent event) {
        super.onRelease(event);
        clickEnded();
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        return takesKey(Inputs.of(event)) || super.keyPressed(event);
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        return takesKeyUp(Inputs.of(event)) || super.keyReleased(event);
    }
}
