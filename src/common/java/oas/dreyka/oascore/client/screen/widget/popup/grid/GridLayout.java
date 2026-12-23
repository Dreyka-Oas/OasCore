package oas.dreyka.oascore.client.screen.widget.popup.grid;

import oas.dreyka.oascore.config.Numbers;

/** Where the parts of the grid are: a window in the middle of the screen, title and search on top, message at the bottom. */
final class GridLayout {
    static final int CELL = 20;
    static final int PADDING = 8;
    static final int TITLE_HEIGHT = 14;
    static final int BOX_HEIGHT = 20;
    static final int GAP = 4;
    static final int MESSAGE_HEIGHT = 12;
    static final int CROSS = 12;
    private static final int CROSS_LIFT = 2;
    private static final int SCREEN_MARGIN = 8;
    private static final int MOST_COLUMNS = 18;
    private static final int MOST_ROWS = 12;
    private static final int AROUND_CELLS = 2 * PADDING + TITLE_HEIGHT + BOX_HEIGHT + GAP + GAP + MESSAGE_HEIGHT;

    private final int screenWidth;
    private final int columns;
    private final GridScroll scroll = new GridScroll(this);
    private int screenHeight;
    private int rows = 1;

    GridLayout(int screenWidth) {
        this.screenWidth = screenWidth;
        int room = screenWidth - 2 * SCREEN_MARGIN - 2 * PADDING - GAP - GridScroll.BAR_WIDTH;
        this.columns = Numbers.clamp(room / CELL, 1, MOST_COLUMNS);
    }

    /** The window holds the rows the screen has room for, never more than the whole list needs. */
    void fit(int height, int allCells) {
        screenHeight = height;
        int roomRows = Numbers.clamp((height - 2 * SCREEN_MARGIN - AROUND_CELLS) / CELL, 1, MOST_ROWS);
        rows = Math.max(1, Math.min(roomRows, rowsFor(allCells)));
        scroll.to(scroll.firstRow());
    }

    GridScroll scroll() {
        return scroll;
    }

    int rows() {
        return rows;
    }

    int columns() {
        return columns;
    }

    int rowsFor(int cells) {
        return (cells + columns - 1) / columns;
    }

    int width() {
        return 2 * PADDING + columns * CELL + GAP + GridScroll.BAR_WIDTH;
    }

    int height() {
        return AROUND_CELLS + rows * CELL;
    }

    int left() {
        return (screenWidth - width()) / 2;
    }

    int top() {
        return Math.max(0, (screenHeight - height()) / 2);
    }

    int contentLeft() {
        return left() + PADDING;
    }

    int contentWidth() {
        return width() - 2 * PADDING;
    }

    int titleTop() {
        return top() + PADDING;
    }

    int screenWidth() {
        return screenWidth;
    }

    int screenHeight() {
        return screenHeight;
    }

    int crossLeft() {
        return contentLeft() + contentWidth() - CROSS;
    }

    int crossTop() {
        return titleTop() - CROSS_LIFT;
    }

    boolean onCross(double mouseX, double mouseY) {
        return mouseX >= crossLeft() && mouseX < crossLeft() + CROSS && mouseY >= crossTop() && mouseY < crossTop() + CROSS;
    }

    int boxTop() {
        return titleTop() + TITLE_HEIGHT;
    }

    int cellsTop() {
        return boxTop() + BOX_HEIGHT + GAP;
    }

    int cellsHeight() {
        return rows * CELL;
    }

    int messageTop() {
        return cellsTop() + cellsHeight() + GAP;
    }

    int cellX(int index) {
        return contentLeft() + index % columns * CELL;
    }

    int cellY(int index) {
        return cellsTop() + (index / columns - scroll.firstRow()) * CELL;
    }

    boolean contains(double mouseX, double mouseY) {
        return mouseX >= left() && mouseX < left() + width() && mouseY >= top() && mouseY < top() + height();
    }

    boolean onBox(double mouseX, double mouseY) {
        return mouseX >= contentLeft() && mouseX < contentLeft() + contentWidth()
            && mouseY >= boxTop() && mouseY < boxTop() + BOX_HEIGHT;
    }

    /** The cell under the pointer, -1 when there is none. */
    int cellAt(double mouseX, double mouseY) {
        double x = mouseX - contentLeft();
        double y = mouseY - cellsTop();
        if (x < 0 || x >= columns * CELL || y < 0 || y >= cellsHeight()) {
            return -1;
        }
        int index = (scroll.firstRow() + (int) y / CELL) * columns + (int) x / CELL;
        return index < scroll.count() ? index : -1;
    }
}
