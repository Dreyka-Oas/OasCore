package oas.dreyka.oascore.client.screen;

import oas.dreyka.oascore.client.screen.column.ModColumn;
import oas.dreyka.oascore.client.screen.row.OptionRow;

public record ScreenLayout(int columnWidth, int listWidth, int rowContentWidth) {
    public static final int CONTROLS_WIDTH = OptionRow.CONTROL_WIDTH + 24;
    public static final int NAME_GAP = 8;
    public static final int NAME_FLOOR = 100;
    static final int TOP = 48;
    public static final int BOTTOM = 52;
    private static final int SEPARATOR = 1;

    public static ScreenLayout of(int screenWidth) {
        ScreenLayout full = at(screenWidth, ModColumn.WIDTH);
        return full.stacked() ? at(screenWidth, ModColumn.COMPACT_WIDTH) : full;
    }

    public static boolean stacks(int contentWidth) {
        return contentWidth - CONTROLS_WIDTH - NAME_GAP < NAME_FLOOR;
    }

    public static int nameWidth(int contentWidth) {
        return stacks(contentWidth) ? contentWidth : contentWidth - CONTROLS_WIDTH - NAME_GAP;
    }

    private static ScreenLayout at(int screenWidth, int columnWidth) {
        int listWidth = screenWidth - columnWidth - SEPARATOR;
        return new ScreenLayout(columnWidth, listWidth, OptionList.rowContentWidth(listWidth));
    }

    public boolean stacked() {
        return stacks(rowContentWidth);
    }

    public int nameWidth() {
        return nameWidth(rowContentWidth);
    }

    public int rowHeight() {
        return stacked() ? OptionList.STACKED_ROW_HEIGHT : OptionList.ROW_HEIGHT;
    }

    int listHeight(int screenHeight) {
        return screenHeight - TOP - BOTTOM;
    }

    int listX() {
        return columnWidth + SEPARATOR;
    }
}
