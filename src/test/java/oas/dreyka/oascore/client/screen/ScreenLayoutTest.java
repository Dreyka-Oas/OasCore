package oas.dreyka.oascore.client.screen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import oas.dreyka.oascore.client.screen.column.ModColumn;
import org.junit.jupiter.api.Test;

/** Checks that the parts of the screen fit at every width. */
class ScreenLayoutTest {
    @Test
    void everyWidthLeavesRoomForTheNameBesideOrAboveTheControls() {
        for (int width = 320; width <= 1200; width++) {
            ScreenLayout layout = ScreenLayout.of(width);
            int nameSpan = layout.stacked() ? 0 : layout.nameWidth() + ScreenLayout.NAME_GAP;
            assertTrue(layout.nameWidth() >= ScreenLayout.NAME_FLOOR, "name width at " + width);
            assertTrue(layout.rowContentWidth() >= ScreenLayout.CONTROLS_WIDTH + nameSpan, "controls at " + width);
        }
    }

    @Test
    void aSmallWindowShrinksTheColumnAndPutsNamesAboveTheirControls() {
        ScreenLayout narrow = ScreenLayout.of(320);

        assertTrue(narrow.columnWidth() < ModColumn.WIDTH);
        assertTrue(narrow.stacked());
    }

    @Test
    void theUsualWindowKeepsOneLinePerSetting() {
        ScreenLayout usual = ScreenLayout.of(480);

        assertFalse(usual.stacked());
        assertEquals(ModColumn.WIDTH, usual.columnWidth());
    }

    @Test
    void theListStartsOnePixelAfterTheColumnAndRunsToTheRightEdge() {
        for (int width : new int[] {320, 480, 640, 1200}) {
            ScreenLayout layout = ScreenLayout.of(width);

            assertEquals(layout.columnWidth() + 1, layout.listX(), "list start at " + width);
            assertEquals(width, layout.listX() + layout.listWidth(), "list end at " + width);
        }
    }
}
