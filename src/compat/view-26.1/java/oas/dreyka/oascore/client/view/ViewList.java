package oas.dreyka.oascore.client.view;

import java.util.Optional;
import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.client.input.PreeditEvent;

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
        return !single;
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
