package oas.dreyka.oascore.client.screen.widget.popup.bar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.Test;

/** A held scrollbar stays in its list, goes the way of the pointer and lets go. */
class BarDragTest {
    @Test
    void anyBarStaysInItsListAndFollowsThePointer() {
        long seed = System.nanoTime();
        System.out.println("BarDragTest seed " + seed);
        Random random = new Random(seed);
        for (int turn = 0; turn < 500; turn++) {
            int height = 1 + random.nextInt(1000);
            int handle = 1 + random.nextInt(height);
            int last = 1 + random.nextInt(100_000);
            int[] first = {0};
            Bar bar = new Bar(10, 6, 20, height, 20, handle, last, line -> first[0] = line);
            BarDrag hand = new BarDrag();
            String at = "seed " + seed + ", turn " + turn;
            assertTrue(hand.press(12, 20, bar), at);
            int before = 0;
            for (int y = -50; y < height + 80; y += 7) {
                hand.drag(y, bar);
                assertTrue(first[0] >= before && first[0] <= last, at);
                before = first[0];
            }
            hand.drag(1e12, bar);
            assertEquals(height > handle ? last : first[0], first[0], at);
        }
    }

    @Test
    void aPressBesideTheBarHoldsNothing() {
        Bar bar = new Bar(10, 6, 20, 100, 20, 10, 5, line -> {
            throw new AssertionError("moved");
        });
        BarDrag hand = new BarDrag();
        assertFalse(hand.press(9, 50, bar));
        assertFalse(hand.press(16, 50, bar));
        assertFalse(hand.press(12, 120, bar));
        assertFalse(hand.drag(50, bar));
        assertFalse(hand.release());
    }
}
