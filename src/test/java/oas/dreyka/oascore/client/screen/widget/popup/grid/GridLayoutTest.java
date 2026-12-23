package oas.dreyka.oascore.client.screen.widget.popup.grid;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import oas.dreyka.oascore.client.screen.widget.popup.bar.BarDrag;
import org.junit.jupiter.api.Test;

/** Checks the size and the scrolling of the grid of icons. */
class GridLayoutTest {
    @Test
    void theWindowStaysInsideTheSmallestScreen() {
        GridLayout layout = fitted(320, 240, 1500);
        assertTrue(layout.left() >= 0 && layout.left() + layout.width() <= 320);
        assertTrue(layout.top() >= 0 && layout.top() + layout.height() <= 240);
    }

    @Test
    void thePointerFindsTheCellItIsOn() {
        GridLayout layout = fitted(640, 360, 1500);
        layout.scroll().to(3);
        for (int index = layout.scroll().firstShown(); index < layout.scroll().endShown(); index++) {
            assertEquals(index, layout.cellAt(layout.cellX(index) + 10, layout.cellY(index) + 10));
        }
        assertEquals(-1, layout.cellAt(layout.contentLeft() - 1, layout.cellsTop() + 1));
    }

    @Test
    void thereIsNoCellAfterTheLastOne() {
        GridLayout layout = fitted(640, 360, 3);
        assertEquals(-1, layout.cellAt(layout.cellX(3) + 1, layout.cellY(3) + 1));
        assertFalse(layout.scroll().barShown());
    }

    @Test
    void scrollingStopsAtBothEnds() {
        GridLayout layout = fitted(640, 360, 1500);
        layout.scroll().by(1);
        assertEquals(0, layout.scroll().firstRow());
        layout.scroll().to(Integer.MAX_VALUE);
        assertEquals(1500, layout.scroll().endShown());
        assertEquals(layout.cellsTop() + layout.cellsHeight(), layout.scroll().handleTop() + layout.scroll().handleHeight());
    }

    @Test
    void aClickOnTheBarGoesToThatPart() {
        GridLayout layout = fitted(640, 360, 1500);
        BarDrag hand = new BarDrag();
        double x = layout.scroll().barX() + 1;
        hand.press(x, layout.cellsTop() + layout.cellsHeight() - 1, layout.scroll().bar().orElseThrow());
        assertEquals(1500, layout.scroll().endShown());
        hand.press(x, layout.cellsTop(), layout.scroll().bar().orElseThrow());
        assertEquals(0, layout.scroll().firstRow());
    }

    @Test
    void theHeldBarFollowsThePointerUntilLetGo() {
        GridLayout layout = fitted(640, 360, 1500);
        BarDrag hand = new BarDrag();
        hand.press(layout.scroll().barX() + 1, layout.scroll().handleTop() + 1, layout.scroll().bar().orElseThrow());
        assertEquals(0, layout.scroll().firstRow());
        assertTrue(hand.drag(10_000, layout.scroll().bar().orElseThrow()));
        assertEquals(1500, layout.scroll().endShown());
        assertTrue(hand.drag(-10_000, layout.scroll().bar().orElseThrow()));
        assertEquals(0, layout.scroll().firstRow());
        assertTrue(hand.release());
        assertFalse(hand.drag(10_000, layout.scroll().bar().orElseThrow()));
        assertEquals(0, layout.scroll().firstRow());
    }

    @Test
    void fewerCellsBringTheListBackToItsStart() {
        GridLayout layout = fitted(640, 360, 1500);
        layout.scroll().to(40);
        layout.scroll().showCount(5);
        assertEquals(0, layout.scroll().firstShown());
        assertEquals(5, layout.scroll().endShown());
    }

    @Test
    void aShortListLeavesNoEmptyRowUnderTheCells() {
        GridLayout tall = fitted(640, 1080, 1500);
        GridLayout layout = fitted(640, 1080, 9 * new GridLayout(640).columns());
        assertEquals(9 * GridLayout.CELL, layout.cellsHeight());
        assertTrue(layout.height() < tall.height());
    }

    @Test
    void aSearchKeepsTheWindowSize() {
        GridLayout layout = fitted(640, 1080, 9 * new GridLayout(640).columns());
        int height = layout.height();
        layout.scroll().showCount(2);
        assertEquals(height, layout.height());
    }

    @Test
    void anEmptyListKeepsOneRow() {
        assertEquals(GridLayout.CELL, fitted(640, 1080, 0).cellsHeight());
    }

    private static GridLayout fitted(int width, int height, int count) {
        GridLayout layout = new GridLayout(width);
        layout.fit(height, count);
        layout.scroll().showCount(count);
        return layout;
    }
}
