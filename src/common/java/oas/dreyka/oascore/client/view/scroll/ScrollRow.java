package oas.dreyka.oascore.client.view.scroll;

import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import oas.dreyka.oascore.client.view.Canvas;
import oas.dreyka.oascore.client.view.ViewList;

/** One row of a ScrollList. The list places it, the row places and draws what it holds. */
public abstract class ScrollRow {
    public static final int PADDING = 2;

    private ViewList list;
    private GuiEventListener focusedAlone;
    private int x;
    private int y;
    private int width;

    public abstract int height();

    protected abstract void draw(Canvas canvas, int mouseX, int mouseY, boolean hovered);

    public List<AbstractWidget> widgets() {
        return List.of();
    }

    protected void widthChanged() {
    }

    /**
     * The row has its place, drawn or not: its widgets move here. One left behind by a row out of sight would take the
     * clicks meant for the row now there.
     */
    protected void placed() {
    }

    protected void beforeClick() {
    }

    protected void afterClick() {
    }

    final boolean around(BooleanSupplier widgets) {
        beforeClick();
        boolean handled = widgets.getAsBoolean();
        afterClick();
        return handled;
    }

    final void attach(ViewList owner) {
        list = owner;
    }

    public final void place(int x, int y, int width) {
        this.x = x;
        this.y = y;
        if (width != this.width) {
            this.width = width;
            widthChanged();
        }
        placed();
    }

    /** Gives the keyboard to one of the widgets of this row. */
    public final void focus(AbstractWidget widget) {
        if (list != null) {
            list.setFocused(widget);
            return;
        }
        if (focusedAlone != null && focusedAlone != widget) {
            focusedAlone.setFocused(false);
        }
        widget.setFocused(true);
        focusedAlone = widget;
    }

    public final boolean hasFocus(AbstractWidget widget) {
        return (list != null ? list.getFocused() : focusedAlone) == widget;
    }

    public final int x() {
        return x;
    }

    public final int y() {
        return y;
    }

    public final int width() {
        return width;
    }

    public final int left() {
        return x + PADDING;
    }

    public final int top() {
        return y + PADDING;
    }

    public final int right() {
        return x + width - PADDING;
    }

    public final int bottom() {
        return y + height() - PADDING;
    }

    public final int middle() {
        return y + height() / 2;
    }

    public final int contentWidth() {
        return width - 2 * PADDING;
    }
}
