package oas.dreyka.oascore.client.screen.widget.popup.grid;

import oas.dreyka.oascore.config.Numbers;

/** Which rows of the grid the window shows, and the bar right of the cells that moves them. */
final class GridScroll {
    static final int BAR_WIDTH = 6;
    private static final int SHORTEST_HANDLE = 8;

    private final GridLayout layout;
    private int firstRow;
    private int count;

    GridScroll(GridLayout layout) {
        this.layout = layout;
    }

    /** The window keeps its size when a search leaves fewer cells. */
    void showCount(int cells) {
        count = cells;
        to(firstRow);
    }

    void to(int row) {
        firstRow = Numbers.clamp(row, 0, lastFirstRow());
    }

    void by(double amount) {
        to(firstRow + (amount > 0 ? -1 : 1));
    }

    void reveal(int index) {
        int row = index / layout.columns();
        if (row < firstRow) {
            to(row);
        } else if (row >= firstRow + layout.rows()) {
            to(row - layout.rows() + 1);
        }
    }

    int firstRow() {
        return firstRow;
    }

    int count() {
        return count;
    }

    int firstShown() {
        return firstRow * layout.columns();
    }

    int endShown() {
        return Math.min(count, (firstRow + layout.rows()) * layout.columns());
    }

    boolean barShown() {
        return lastFirstRow() > 0;
    }

    int barX() {
        return layout.contentLeft() + layout.columns() * GridLayout.CELL + GridLayout.GAP;
    }

    boolean onBar(double mouseX, double mouseY) {
        return barShown() && mouseX >= barX() && mouseX < barX() + BAR_WIDTH
            && mouseY >= layout.cellsTop() && mouseY < layout.cellsTop() + layout.cellsHeight();
    }

    /** A click on the bar goes straight to that part of the list. */
    void toPointer(double mouseY) {
        double part = (mouseY - layout.cellsTop() - handleHeight() / 2.0) / Math.max(1, layout.cellsHeight() - handleHeight());
        to((int) Math.round(part * lastFirstRow()));
    }

    int handleHeight() {
        int cellsHeight = layout.cellsHeight();
        return Numbers.clamp((long) cellsHeight * layout.rows() / Math.max(1, layout.rowsFor(count)), SHORTEST_HANDLE, cellsHeight);
    }

    int handleTop() {
        return layout.cellsTop() + (layout.cellsHeight() - handleHeight()) * firstRow / Math.max(1, lastFirstRow());
    }

    private int lastFirstRow() {
        return Math.max(0, layout.rowsFor(count) - layout.rows());
    }
}
