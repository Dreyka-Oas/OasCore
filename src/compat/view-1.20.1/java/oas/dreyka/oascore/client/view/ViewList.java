package oas.dreyka.oascore.client.view;

import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;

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
        return mouseClicked(click.x(), click.y(), click.button());
    }

    public boolean press(KeyPress key) {
        return keyPressed(key.key(), key.scancode(), key.modifiers());
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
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
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!isMouseOver(mouseX, mouseY)) {
            return false;
        }
        Click click = new Click(mouseX, mouseY, button, 0, OldClicks.doubled());
        if (takesClick(click)) {
            return true;
        }
        if (!deliver(click, () -> ContainerEventHandler.super.mouseClicked(mouseX, mouseY, button))) {
            setFocused(null);
        }
        // A list that is one stop leaves the keyboard where it was, in the search box.
        return !single();
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        clickEnded();
        if (isDragging() && getFocused() != null) {
            // The game only tells the widget under the pointer, a drag let go elsewhere would never end.
            setDragging(false);
            return getFocused().mouseReleased(mouseX, mouseY, button);
        }
        return ContainerEventHandler.super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        return takesDrag(mouseY) || ContainerEventHandler.super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        return ContainerEventHandler.super.mouseScrolled(mouseX, mouseY, amount) || takesScroll(amount);
    }

    @Override
    public boolean keyPressed(int key, int scancode, int modifiers) {
        return takesKey(new KeyPress(key, scancode, modifiers)) || ContainerEventHandler.super.keyPressed(key, scancode, modifiers);
    }

    @Override
    public boolean keyReleased(int key, int scancode, int modifiers) {
        return ContainerEventHandler.super.keyReleased(key, scancode, modifiers);
    }

    @Override
    public boolean charTyped(char letter, int modifiers) {
        return ContainerEventHandler.super.charTyped(letter, modifiers);
    }

    @Override
    public ComponentPath nextFocusPath(FocusNavigationEvent event) {
        return single() ? super.nextFocusPath(event) : ContainerEventHandler.super.nextFocusPath(event);
    }
}
