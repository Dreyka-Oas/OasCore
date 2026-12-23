package oas.dreyka.oascore.client.screen.widget.popup;

import java.util.Optional;
import java.util.stream.IntStream;
import net.minecraft.client.gui.components.AbstractWidget;
import oas.dreyka.oascore.client.screen.widget.popup.bar.Bar;
import oas.dreyka.oascore.config.Numbers;

/** Where the popup of choices goes and which of its rows are visible. */
final class ChoiceWindow {
    static final int ITEM_HEIGHT = 14;
    static final int PADDING = 3;
    static final int SCROLLBAR_WIDTH = 6;
    private static final int SHORTEST_HANDLE = 8;
    private static final int SCROLLBAR_INSET = 3;

    private final AbstractWidget anchor;
    private final int size;
    private int highlighted;
    private int first;
    private int rows;
    private int top;
    private int screenHeight = Integer.MAX_VALUE;

    ChoiceWindow(AbstractWidget anchor, int size, int highlighted) {
        this.anchor = anchor;
        this.size = size;
        this.highlighted = highlighted;
    }

    void keepPlace(ChoiceWindow previous) {
        highlighted = Numbers.clamp(previous.highlighted, 0, Math.max(size - 1, 0));
        first = previous.first;
    }

    void fit(int screenHeight) {
        this.screenHeight = screenHeight;
        followAnchor();
        move(0);
    }

    void followAnchor() {
        int below = screenHeight - anchorBottom();
        int whole = size * ITEM_HEIGHT + 2 * PADDING;
        int room = whole <= below ? below : Math.max(below, anchor.getY());
        rows = Numbers.clamp((room - 2 * PADDING) / ITEM_HEIGHT, 1, Math.max(size, 1));
        first = Numbers.clamp(first, 0, Math.max(size - rows, 0));
        top = top(anchor.getY(), anchorBottom(), height(), screenHeight);
    }

    Optional<Bar> bar() {
        if (!scrolls()) {
            return Optional.empty();
        }
        int trackTop = top + PADDING;
        int trackHeight = rows * ITEM_HEIGHT;
        int handleHeight = Numbers.clamp((long) trackHeight * rows / size, SHORTEST_HANDLE, trackHeight);
        int handleTop = trackTop + (trackHeight - handleHeight) * first / (size - rows);
        return Optional.of(new Bar(scrollbarX(), SCROLLBAR_WIDTH, trackTop, trackHeight, handleTop, handleHeight,
            size - rows, line -> first = line));
    }

    void highlight(int index) {
        highlighted = index;
    }

    int highlighted() {
        return highlighted;
    }

    void move(int step) {
        highlighted = Numbers.clamp(highlighted + step, 0, Math.max(size - 1, 0));
        first = Numbers.clamp(first, highlighted - rows + 1, highlighted);
    }

    void scroll(double amount) {
        first = Numbers.clamp(first + (amount > 0 ? -1 : 1), 0, Math.max(size - rows, 0));
    }

    boolean contains(double mouseX, double mouseY) {
        return mouseX >= anchor.getX() && mouseX < anchorRight() && mouseY >= top && mouseY < top + height();
    }

    IntStream drawnRows() {
        return IntStream.range(first, Math.min(first + rows, size));
    }

    int rowTop(int index) {
        return top + PADDING + (index - first) * ITEM_HEIGHT;
    }

    int indexAt(double mouseX, double mouseY) {
        if (!contains(mouseX, mouseY) || (scrolls() && mouseX >= scrollbarX())) {
            return -1;
        }
        int offset = (int) Math.floor((mouseY - top - PADDING) / ITEM_HEIGHT);
        int index = first + offset;
        return offset >= 0 && offset < rows && index < size ? index : -1;
    }

    boolean scrolls() {
        return size > rows;
    }

    int scrollbarX() {
        return anchorRight() - SCROLLBAR_INSET - SCROLLBAR_WIDTH;
    }

    int textRight() {
        return scrolls() ? scrollbarX() : anchorRight() - SCROLLBAR_INSET;
    }

    int top() {
        return top;
    }

    int first() {
        return first;
    }

    int rows() {
        return rows;
    }

    int size() {
        return size;
    }

    int height() {
        return rows * ITEM_HEIGHT + 2 * PADDING;
    }

    private int anchorBottom() {
        return anchor.getY() + anchor.getHeight();
    }

    private int anchorRight() {
        return anchor.getX() + anchor.getWidth();
    }

    static int top(int anchorTop, int anchorBottom, int height, int screenHeight) {
        int top = anchorBottom + height <= screenHeight ? anchorBottom : anchorTop - height;
        return Numbers.clamp(top, 0, Math.max(0, screenHeight - height));
    }
}
