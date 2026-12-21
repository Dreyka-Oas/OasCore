package oas.dreyka.oascore.client.view.scroll;

import java.util.List;
import oas.dreyka.oascore.client.view.Canvas;
import oas.dreyka.oascore.client.view.Click;
import oas.dreyka.oascore.client.view.ListFrame;

/** What is drawn of a list: its background, the rows in view, and the bar right of them whose handle can be dragged. */
final class ScrollFrame {
    private static final int GAP = 8;
    private static final int WIDTH = 6;
    private static final int SHORTEST_HANDLE = 32;
    private static final int HANDLE_ROOM = 8;

    private final ScrollList<? extends ScrollRow> list;
    private boolean dragging;
    private double dragY;

    ScrollFrame(ScrollList<? extends ScrollRow> list) {
        this.list = list;
    }

    <R extends ScrollRow> void draw(ScrollList<R> drawn, Canvas canvas, int mouseX, int mouseY) {
        int top = drawn.getY();
        int bottom = top + drawn.getHeight();
        ListFrame.draw(canvas, drawn.getX(), top, drawn.getWidth(), drawn.getHeight(), (int) drawn.scroll());
        R hovered = drawn.isMouseOver(mouseX, mouseY) ? rowAt(drawn.rows(), mouseX, mouseY) : null;
        canvas.clip(drawn.getX(), top, drawn.getX() + drawn.getWidth(), bottom);
        for (R row : drawn.rows()) {
            if (row.y() + row.height() >= top && row.y() <= bottom) {
                drawn.drawUnder(canvas, row);
                row.draw(canvas, mouseX, mouseY, row == hovered);
            }
        }
        canvas.unclip();
        drawBar(canvas);
    }

    <R extends ScrollRow> R rowAt(List<R> rows, double mouseX, double mouseY) {
        return rows.stream()
            .filter(row -> mouseX >= row.x() && mouseX < row.x() + row.width())
            .filter(row -> mouseY >= row.y() && mouseY < row.y() + row.height())
            .findFirst().orElse(null);
    }

    private void drawBar(Canvas canvas) {
        int maxScroll = list.maxScroll();
        if (maxScroll > 0) {
            canvas.sprite("minecraft:widget/scroller_background", x(), list.getY(), WIDTH, list.getHeight());
            int handleY = list.getY() + (int) list.scroll() * (list.getHeight() - handleHeight()) / maxScroll;
            canvas.sprite("minecraft:widget/scroller", x(), handleY, WIDTH, handleHeight());
        }
    }

    boolean grab(Click click) {
        dragging = click.isLeft() && list.maxScroll() > 0 && click.x() >= x() && click.x() < x() + WIDTH;
        dragY = click.y();
        return dragging;
    }

    boolean drag(double mouseY) {
        if (!dragging) {
            return false;
        }
        double perPixel = Math.max(1, (double) list.maxScroll() / (list.getHeight() - handleHeight()));
        double moved = mouseY - dragY;
        dragY = mouseY;
        int top = list.getY();
        list.scrollTo(mouseY < top ? 0 : mouseY > top + list.getHeight() ? list.maxScroll() : list.scroll() + moved * perPixel);
        return true;
    }

    void letGo() {
        dragging = false;
    }

    private int x() {
        return list.getX() + list.getWidth() / 2 + list.rowWidth() / 2 + GAP;
    }

    private int handleHeight() {
        int height = list.getHeight();
        int content = list.maxScroll() + height;
        return Math.max(Math.min(SHORTEST_HANDLE, height - HANDLE_ROOM), height * height / content);
    }
}
