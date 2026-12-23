package oas.dreyka.oascore.client.screen.widget.popup.grid;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.Test;

/** The closing cross stays inside the window, clear of the rest, and a click on it closes. */
class GridCrossTest {
    @Test
    void theCrossClosesOnAnyScreen() {
        long seed = System.nanoTime();
        System.out.println("GridCrossTest seed " + seed);
        Random random = new Random(seed);
        for (int turn = 0; turn < 500; turn++) {
            int width = turn == 0 ? 0 : 1 + random.nextInt(4000);
            int height = turn == 0 ? 0 : 1 + random.nextInt(3000);
            GridLayout layout = new GridLayout(width);
            layout.fit(height, random.nextInt(2000));
            GridInput input = new GridInput(layout, id -> { });
            double x = layout.crossLeft() + random.nextInt(GridLayout.CROSS);
            double y = layout.crossTop() + random.nextInt(GridLayout.CROSS);
            String at = "seed " + seed + ", screen " + width + "x" + height;
            assertTrue(layout.contains(x, y), at);
            assertFalse(layout.onBox(x, y), at);
            assertTrue(layout.cellAt(x, y) == GridInput.NONE, at);
            assertFalse(input.click(x, y, null), at);
        }
    }

    @Test
    void besideTheCrossStaysOpen() {
        GridLayout layout = new GridLayout(854);
        layout.fit(480, 100);
        GridInput input = new GridInput(layout, id -> { });
        assertTrue(input.click(layout.crossLeft() - 1, layout.crossTop(), null));
    }
}
