package oas.dreyka.oascore.client.view;

import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.PreeditEvent;

/** The events of the game version, given to the list in the shape the mod reads them. */
public abstract class ViewList extends FocusList implements ContainerEventHandler {
    protected ViewList(boolean single) {
        super(single);
    }

    protected abstract void drawList(Canvas canvas, int mouseX, int mouseY);

    protected abstract boolean takesClick(Click click);

    /** Wraps the click given to the widgets inside. */
    protected abstract boolean deliver(Click click, BooleanSupplier widgets);

    protected abstract boolean takesDrag(double mouseY);

    protected abstract void clickEnded();

    protected abstract boolean takesScroll(double amount);

    protected abstract boolean takesKey(KeyPress key);

    public boolean click(Click click) {
        return mouseClicked(Inputs.event(click), click.doubled());
    }

    public boolean press(KeyPress key) {
        return keyPressed(Inputs.event(key));
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        drawList(new Canvas(graphics), mouseX, mouseY);
    }

    @Override
    public GuiEventListener getFocused() {
        return held();
    }

    @Override
    public void setFocused(GuiEventListener widget) {
        hold(widget);
    }

    @Override
    public boolean isDragging() {
        return dragged();
    }

    @Override
    public void setDragging(boolean dragging) {
        drag(dragging);
    }

    @Override
    protected final List<? extends GuiEventListener> widgets() {
        return children();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        if (!isMouseOver(event.x(), event.y())) {
            return false;
        }
        Click click = Inputs.of(event, doubled);
        if (takesClick(click)) {
            return true;
        }
        if (!deliver(click, () -> ContainerEventHandler.super.mouseClicked(event, doubled))) {
            setFocused(null);
        }
        // A list that is one stop leaves the keyboard where it was, in the search box.
        return !single();
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        clickEnded();
        return ContainerEventHandler.super.mouseReleased(event);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        return takesDrag(event.y()) || ContainerEventHandler.super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double sideways, double amount) {
        return ContainerEventHandler.super.mouseScrolled(mouseX, mouseY, sideways, amount) || takesScroll(amount);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        return takesKey(Inputs.of(event)) || ContainerEventHandler.super.keyPressed(event);
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        return ContainerEventHandler.super.keyReleased(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        return ContainerEventHandler.super.charTyped(event);
    }

    @Override
    public boolean preeditUpdated(PreeditEvent event) {
        return ContainerEventHandler.super.preeditUpdated(event);
    }

    @Override
    public ComponentPath nextFocusPath(FocusNavigationEvent event) {
        return single() ? super.nextFocusPath(event) : ContainerEventHandler.super.nextFocusPath(event);
    }
}
