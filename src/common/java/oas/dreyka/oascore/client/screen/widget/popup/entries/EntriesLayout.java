package oas.dreyka.oascore.client.screen.widget.popup.entries;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import oas.dreyka.oascore.config.Numbers;

/** Where each part of the list panel goes, above or below its button. */
final class EntriesLayout {
    static final int MOST_LINES = 8;
    static final int LINE = 16;
    static final int TAIL_LINE = 12;
    static final int BOX_HEIGHT = 20;
    static final int PADDING = 4;
    static final int MARGIN = 6;
    static final int CROSS = 14;
    static final int SCROLLBAR_WIDTH = 6;
    private static final int FEWEST_LINES_UNDER = 3;
    private static final int GAP = 3;
    private static final int SCROLLBAR_GAP = 2;

    private final AbstractWidget anchor;
    private final EntriesContent content;
    private int first;
    private int rows;
    private int top;
    private int screenHeight = Integer.MAX_VALUE;

    EntriesLayout(AbstractWidget anchor, EntriesContent content) {
        this.anchor = anchor;
        this.content = content;
    }

    void fit(int screenHeight) {
        this.screenHeight = screenHeight;
        follow();
    }

    void follow() {
        int count = content.count();
        int fixed = 2 * PADDING + countHeight() + BOX_HEIGHT + GAP + content.tailRoom() * TAIL_LINE;
        int anchorBottom = anchor.getY() + anchor.getHeight();
        int below = screenHeight - anchorBottom;
        boolean under = fixed + Math.min(count, FEWEST_LINES_UNDER) * LINE <= below || below >= anchor.getY();
        int room = under ? below : anchor.getY();
        rows = Numbers.clamp((room - fixed) / LINE, Math.min(count, 1), Math.min(count, MOST_LINES));
        first = Numbers.clamp(first, 0, lastFirst());
        int wanted = under ? anchorBottom : anchor.getY() - height();
        top = Numbers.clamp(wanted, 0, Math.max(0, screenHeight - height()));
    }

    void keepFirst(EntriesLayout previous) {
        first = previous.first;
    }

    void scroll(double amount) {
        first = Numbers.clamp(first + (amount > 0 ? -1 : 1), 0, lastFirst());
    }

    int first() {
        return first;
    }

    int rows() {
        return rows;
    }

    int top() {
        return top;
    }

    int left() {
        return anchor.getX();
    }

    int right() {
        return anchor.getX() + anchor.getWidth();
    }

    int count() {
        return content.count();
    }

    int width() {
        return anchor.getWidth();
    }

    int height() {
        int tail = content.tailLines();
        return 2 * PADDING + rows * LINE + countHeight() + BOX_HEIGHT + (tail > 0 ? GAP + tail * TAIL_LINE : 0);
    }

    int lineTop(int index) {
        return top + PADDING + (index - first) * LINE;
    }

    int boxTop() {
        return top + PADDING + rows * LINE + countHeight();
    }

    int tailTop() {
        return boxTop() + BOX_HEIGHT + GAP;
    }

    boolean scrolls() {
        return content.count() > rows;
    }

    int textRight() {
        return right() - MARGIN - (scrolls() ? SCROLLBAR_WIDTH + SCROLLBAR_GAP : 0);
    }

    int crossX() {
        return textRight() - CROSS;
    }

    boolean onCross(double mouseX) {
        return mouseX >= crossX() && mouseX < crossX() + CROSS;
    }

    ScreenRectangle line(int index) {
        return new ScreenRectangle(anchor.getX(), lineTop(index), textRight() - anchor.getX(), LINE);
    }

    boolean contains(double mouseX, double mouseY) {
        return mouseX >= anchor.getX() && mouseX < right() && mouseY >= top && mouseY < top + height();
    }

    boolean onBox(double mouseY) {
        return mouseY >= boxTop() && mouseY < boxTop() + BOX_HEIGHT;
    }

    int entryAt(double mouseX, double mouseY) {
        int index = first + (int) Math.floor((mouseY - top - PADDING) / LINE);
        boolean inside = contains(mouseX, mouseY) && mouseX < textRight() && mouseY >= top + PADDING;
        return inside && index < first + rows && index < content.count() ? index : -1;
    }

    int tailLineAt(double mouseX, double mouseY) {
        boolean inTail = contains(mouseX, mouseY) && mouseY >= tailTop();
        return inTail ? (int) Math.floor((mouseY - tailTop()) / TAIL_LINE) : -1;
    }

    private int lastFirst() {
        return Math.max(content.count() - rows, 0);
    }

    private int countHeight() {
        return content.full() ? TAIL_LINE : 0;
    }
}
