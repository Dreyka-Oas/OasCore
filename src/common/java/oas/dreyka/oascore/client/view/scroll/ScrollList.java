package oas.dreyka.oascore.client.view.scroll;

import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.view.Canvas;
import oas.dreyka.oascore.client.view.Click;
import oas.dreyka.oascore.client.view.KeyPress;
import oas.dreyka.oascore.client.view.ViewList;

/** A list of rows of different heights, with the look and the scrolling of the lists of the game. */
public abstract class ScrollList<R extends ScrollRow> extends ViewList {
    private static final int MARGIN = 2;

    private final int step;
    private List<R> rows = List.of();
    private final ScrollFrame frame = new ScrollFrame(this);
    private double scroll;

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
        scrollTo(above < scroll ? above : Math.max(scroll, hiddenBelow));
    }

    /** What the rows before this one take in height. */
    protected final int above(ScrollRow target) {
        return rows.stream().takeWhile(row -> row != target).mapToInt(ScrollRow::height).sum();
    }

    @Override
    protected void drawList(Canvas canvas, int mouseX, int mouseY) {
        frame.draw(this, canvas, mouseX, mouseY);
    }

    @Override
    protected final boolean takesClick(Click click) {
        return frame.grab(click);
    }

    @Override
    protected final boolean deliver(Click click, BooleanSupplier widgets) {
        R row = frame.rowAt(rows, click.x(), click.y());
        if (row == null) {
            return false;
        }
        return row.around(widgets) || click.isLeft() && clickRow(row);
    }

    @Override
    protected final boolean takesDrag(double mouseY) {
        return frame.drag(mouseY);
    }

    @Override
    protected final void clickEnded() {
        frame.letGo();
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
