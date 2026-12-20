package oas.dreyka.oascore.client.view;

import java.util.Optional;
import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.network.chat.Component;

/**
 * A widget that holds other widgets. It is one stop of the Tab key when {@code single}, else each widget inside is one.
 */
public abstract class ViewList extends AbstractWidget implements ContainerEventHandler {
    private final boolean single;
    private GuiEventListener focused;
    private boolean dragging;

    protected ViewList(boolean single) {
        super(0, 0, 0, 0, Component.empty());
        this.single = single;
    }

    protected abstract void drawList(Canvas canvas, int mouseX, int mouseY);

    protected abstract boolean takesClick(Click click);

    /** Wraps the click given to the widgets inside. */
    protected abstract boolean deliver(Click click, BooleanSupplier widgets);

    protected abstract boolean takesDrag(double mouseY);

    protected abstract void clickEnded();

    protected abstract boolean takesScroll(double amount);

    protected abstract boolean takesKey(KeyPress key);

    protected abstract void focusMoved(GuiEventListener widget);

    protected abstract Component narration();

    public void place(int x, int y, int width, int height) {
        setX(x);
        setY(y);
        this.width = width;
        this.height = height;
    }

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
    protected void updateWidgetNarration(NarrationElementOutput output) {
        if (single) {
            output.add(NarratedElementType.TITLE, narration());
            return;
        }
        Optional.<GuiEventListener>ofNullable(focused)
            .or(() -> children().stream().filter(child -> child instanceof AbstractWidget widget && widget.isHovered())
                .map(GuiEventListener.class::cast).findFirst())
            .filter(AbstractWidget.class::isInstance).map(AbstractWidget.class::cast)
            .ifPresent(widget -> widget.updateNarration(output.nest()));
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
        return !single;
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
        return single ? super.nextFocusPath(event) : ContainerEventHandler.super.nextFocusPath(event);
    }

    @Override
    public boolean isFocused() {
        return single ? super.isFocused() : focused != null;
    }

    @Override
    public void setFocused(boolean focused) {
        if (single) {
            super.setFocused(focused);
        } else if (!focused) {
            setFocused(null);
        }
    }

    @Override
    public GuiEventListener getFocused() {
        return focused;
    }

    @Override
    public void setFocused(GuiEventListener widget) {
        if (widget == focused) {
            return;
        }
        if (focused != null) {
            focused.setFocused(false);
        }
        if (widget != null) {
            widget.setFocused(true);
        }
        focused = widget;
        if (widget != null) {
            focusMoved(widget);
        }
    }

    @Override
    public boolean isDragging() {
        return dragging;
    }

    @Override
    public void setDragging(boolean dragging) {
        this.dragging = dragging;
    }
}
