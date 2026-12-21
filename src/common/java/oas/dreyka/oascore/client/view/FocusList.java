package oas.dreyka.oascore.client.view;

import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

/**
 * A widget that holds other widgets and keeps which one has the keyboard. It is one stop of the Tab key when
 * {@code single}, else each widget inside is one.
 */
public abstract class FocusList extends AbstractWidget {
    private final boolean single;
    private GuiEventListener focused;
    private boolean dragging;

    protected FocusList(boolean single) {
        super(0, 0, 0, 0, Component.empty());
        this.single = single;
    }

    protected abstract void focusMoved(GuiEventListener widget);

    protected abstract Component narration();

    public abstract List<? extends GuiEventListener> children();

    protected final boolean single() {
        return single;
    }

    public void place(int x, int y, int width, int height) {
        setX(x);
        setY(y);
        this.width = width;
        this.height = height;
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

    public GuiEventListener getFocused() {
        return focused;
    }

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

    public boolean isDragging() {
        return dragging;
    }

    public void setDragging(boolean dragging) {
        this.dragging = dragging;
    }
}
