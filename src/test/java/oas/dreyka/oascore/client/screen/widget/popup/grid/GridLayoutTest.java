package oas.dreyka.oascore.client.screen.widget.popup.grid;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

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
        layout.scrollTo(3);
        for (int index = layout.firstShown(); index < layout.endShown(); index++) {
            assertEquals(index, layout.cellAt(layout.cellX(index) + 10, layout.cellY(index) + 10));
        }
        assertEquals(-1, layout.cellAt(layout.contentLeft() - 1, layout.cellsTop() + 1));
    }

    @Test
    void thereIsNoCellAfterTheLastOne() {
        GridLayout layout = fitted(640, 360, 3);
        assertEquals(-1, layout.cellAt(layout.cellX(3) + 1, layout.cellY(3) + 1));
        assertFalse(layout.scrolls());
    }

    @Test
    void scrollingStopsAtBothEnds() {
        GridLayout layout = fitted(640, 360, 1500);
        layout.scroll(1);
        assertEquals(0, layout.firstRow());
        layout.scrollTo(Integer.MAX_VALUE);
        assertEquals(1500, layout.endShown());
        assertEquals(layout.cellsTop() + layout.cellsHeight(), layout.handleTop() + layout.handleHeight());
    }

    @Test
    void aClickOnTheBarGoesToThatPart() {
        GridLayout layout = fitted(640, 360, 1500);
        layout.scrollToPointer(layout.cellsTop() + layout.cellsHeight() - 1);
        assertEquals(1500, layout.endShown());
        layout.scrollToPointer(layout.cellsTop());
        assertEquals(0, layout.firstRow());
    }

    @Test
    void fewerCellsBringTheListBackToItsStart() {
        GridLayout layout = fitted(640, 360, 1500);
        layout.scrollTo(40);
        layout.showCount(5);
        assertEquals(0, layout.firstShown());
        assertEquals(5, layout.endShown());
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
        layout.showCount(2);
        assertEquals(height, layout.height());
    }

    @Test
    void anEmptyListKeepsOneRow() {
        assertEquals(GridLayout.CELL, fitted(640, 1080, 0).cellsHeight());
    }

    private static GridLayout fitted(int width, int height, int count) {
        GridLayout layout = new GridLayout(width);
        layout.fit(height, count);
        layout.showCount(count);
        return layout;
    }
}
