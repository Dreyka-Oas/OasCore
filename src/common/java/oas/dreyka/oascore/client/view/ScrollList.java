package oas.dreyka.oascore.client.view;

import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** A list of rows of different heights, with the look and the scrolling of the lists of the game. */
public abstract class ScrollList<R extends ScrollRow> extends ViewList {
    private static final int MARGIN = 2;
    private static final int BAR_GAP = 8;
    private static final int BAR_WIDTH = 6;
    private static final int SHORTEST_HANDLE = 32;
    private static final int HANDLE_ROOM = 8;

    private final int step;
    private List<R> rows = List.of();
    private double scroll;
    private boolean draggingBar;
    private double dragY;

    /** {@code rowHeight} is the usual height, one turn of the wheel goes half of it. */
    protected ScrollList(boolean single, int rowHeight) {
        super(single);
        step = rowHeight / 2;
    }

    protected abstract int rowWidth();

    /** Drawn under the row, before it. */
    protected void drawUnder(Canvas canvas, R row) {
    }

    /** True when the click on the row is done with. */
    protected boolean clickRow(R row) {
        return false;
    }

    public final List<R> rows() {
        return rows;
    }

    public final void show(List<? extends R> shown) {
        setFocused(null);
        rows = List.copyOf(shown);
        rows.forEach(row -> row.attach(this));
        scrollTo(scroll);
    }

    @Override
    public final void place(int x, int y, int width, int height) {
        super.place(x, y, width, height);
        scrollTo(scroll);
    }

    @Override
    public final List<AbstractWidget> children() {
        return rows.stream().flatMap(row -> row.widgets().stream()).toList();
    }

    public final double scroll() {
        return scroll;
    }

    public final int maxScroll() {
        return Math.max(0, rows.stream().mapToInt(ScrollRow::height).sum() + 2 * MARGIN - getHeight());
    }

    public final void scrollTo(double wanted) {
        scroll = Math.max(0, Math.min(wanted, maxScroll()));
        int left = getX() + getWidth() / 2 - rowWidth() / 2;
        int top = getY() + MARGIN - (int) scroll;
        for (R row : rows) {
            row.place(left, top, rowWidth());
            top += row.height();
        }
    }

    public final void scrollToTop(ScrollRow target) {
        scrollTo(above(target));
    }

    protected final void reveal(ScrollRow target) {
        double above = above(target);
        double hiddenBelow = above + target.height() + 2 * MARGIN - getHeight();
        if (above < scroll) {
            scrollTo(above);
        } else if (hiddenBelow > scroll) {
            scrollTo(hiddenBelow);
        }
    }

    /** What the rows before this one take in height. */
    protected final int above(ScrollRow target) {
        return rows.stream().takeWhile(row -> row != target).mapToInt(ScrollRow::height).sum();
    }

    @Override
    protected void drawList(Canvas canvas, int mouseX, int mouseY) {
        ListFrame.draw(canvas, getX(), getY(), getWidth(), getHeight(), (int) scroll);
        R hovered = isMouseOver(mouseX, mouseY) ? rowAt(mouseX, mouseY) : null;
        canvas.clip(getX(), getY(), getX() + getWidth(), getY() + getHeight());
        for (R row : rows) {
            if (row.y() + row.height() >= getY() && row.y() <= getY() + getHeight()) {
                drawUnder(canvas, row);
                row.draw(canvas, mouseX, mouseY, row == hovered);
            }
        }
        canvas.unclip();
        if (maxScroll() > 0) {
            canvas.sprite("minecraft:widget/scroller_background", barX(), getY(), BAR_WIDTH, getHeight());
            int handleY = getY() + (int) scroll * (getHeight() - handleHeight()) / maxScroll();
            canvas.sprite("minecraft:widget/scroller", barX(), handleY, BAR_WIDTH, handleHeight());
        }
    }

    private int barX() {
        return getX() + getWidth() / 2 + rowWidth() / 2 + BAR_GAP;
    }

    private int handleHeight() {
        int content = maxScroll() + getHeight();
        return Math.max(Math.min(SHORTEST_HANDLE, getHeight() - HANDLE_ROOM), getHeight() * getHeight() / content);
    }

    private R rowAt(double mouseX, double mouseY) {
        return rows.stream()
            .filter(row -> mouseX >= row.x() && mouseX < row.x() + row.width())
            .filter(row -> mouseY >= row.y() && mouseY < row.y() + row.height())
            .findFirst().orElse(null);
    }

    @Override
    protected final boolean takesClick(Click click) {
        draggingBar = click.isLeft() && maxScroll() > 0 && click.x() >= barX() && click.x() < barX() + BAR_WIDTH;
        dragY = click.y();
        return draggingBar;
    }

    @Override
    protected final boolean deliver(Click click, BooleanSupplier widgets) {
        R row = rowAt(click.x(), click.y());
        if (row == null) {
            return false;
        }
        row.beforeClick();
        boolean handled = widgets.getAsBoolean();
        row.afterClick();
        return handled || click.isLeft() && clickRow(row);
    }

    @Override
    protected final boolean takesDrag(double mouseY) {
        if (!draggingBar) {
            return false;
        }
        double perPixel = Math.max(1, (double) maxScroll() / (getHeight() - handleHeight()));
        double moved = mouseY - dragY;
        dragY = mouseY;
        scrollTo(mouseY < getY() ? 0 : mouseY > getY() + getHeight() ? maxScroll() : scroll + moved * perPixel);
        return true;
    }

    @Override
    protected final void clickEnded() {
        draggingBar = false;
    }

    @Override
    protected final boolean takesScroll(double amount) {
        scrollTo(scroll - amount * step);
        return true;
    }

    @Override
    protected boolean takesKey(KeyPress key) {
        return false;
    }

    @Override
    protected final void focusMoved(GuiEventListener widget) {
        if (Minecraft.getInstance().getLastInputType().isKeyboard()) {
            rows.stream().filter(row -> row.widgets().contains(widget)).findFirst().ifPresent(this::reveal);
        }
    }

    @Override
    protected Component narration() {
        return CommonComponents.EMPTY;
    }
}
