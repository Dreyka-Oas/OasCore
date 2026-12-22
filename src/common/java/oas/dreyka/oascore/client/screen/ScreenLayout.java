package oas.dreyka.oascore.client.screen;

import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.column.ModColumn;
import oas.dreyka.oascore.client.screen.row.OptionRow;
import oas.dreyka.oascore.client.view.ButtonPress;
import oas.dreyka.oascore.client.view.TextButton;
import oas.dreyka.oascore.client.view.ViewBox;

/** Where each part of the settings screen goes for a given width. */
public record ScreenLayout(int columnWidth, int listWidth, int rowContentWidth) {
    public static final int WIDGET_HEIGHT = 20;
    public static final int WIDE_WIDGET = 200;
    public static final int CONTROLS_WIDTH = OptionRow.CONTROL_WIDTH + 24;
    public static final int NAME_GAP = 8;
    public static final int NAME_FLOOR = 100;
    static final int TITLE_Y = 7;
    static final int TOP = 48;
    public static final int BOTTOM = 52;
    static final Component SEARCH_HINT = Component.translatable("oascore.screen.search");
    private static final int SEPARATOR = 1;
    private static final int SEARCH_Y = 19;
    private static final int DONE_FROM_BOTTOM = 26;

    public static ScreenLayout of(int screenWidth) {
        ScreenLayout full = at(screenWidth, ModColumn.WIDTH);
        return full.stacked() ? at(screenWidth, ModColumn.COMPACT_WIDTH) : full;
    }

    public static boolean stacks(int contentWidth) {
        return contentWidth - CONTROLS_WIDTH - NAME_GAP < NAME_FLOOR;
    }

    /** What controls asking for this much get once the name has its least room. */
    public static int controlsWidth(int contentWidth, int wanted) {
        return Math.min(wanted, contentWidth - NAME_GAP - NAME_FLOOR);
    }

    public static int nameWidth(int contentWidth, int controlsWidth) {
        return stacks(contentWidth) ? contentWidth : contentWidth - controlsWidth - NAME_GAP;
    }

    private static ScreenLayout at(int screenWidth, int columnWidth) {
        int listWidth = screenWidth - columnWidth - SEPARATOR;
        return new ScreenLayout(columnWidth, listWidth, OptionList.rowContentWidth(listWidth));
    }

    public boolean stacked() {
        return stacks(rowContentWidth);
    }

    public int nameWidth() {
        return nameWidth(rowContentWidth, CONTROLS_WIDTH);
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

    static ViewBox searchBox(Font font, int screenWidth, String typed) {
        ViewBox search = new ViewBox(font, WIDE_WIDGET, WIDGET_HEIGHT, SEARCH_HINT);
        search.setPosition((screenWidth - WIDE_WIDGET) / 2, SEARCH_Y);
        search.setValue(typed);
        return search;
    }

    static TextButton doneButton(int screenWidth, int screenHeight, Runnable close) {
        TextButton done = new TextButton(WIDE_WIDGET, WIDGET_HEIGHT, CommonComponents.GUI_DONE,
            ButtonPress.readingItsMessage(CommonComponents.GUI_DONE, close));
        done.setPosition((screenWidth - WIDE_WIDGET) / 2, screenHeight - DONE_FROM_BOTTOM);
        return done;
    }
}
