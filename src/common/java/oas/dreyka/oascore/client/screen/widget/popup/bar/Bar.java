package oas.dreyka.oascore.client.screen.widget.popup.bar;

import java.util.function.IntConsumer;

/** Where a scrollbar is drawn now, how far it goes and how to move it. */
public record Bar(int left, int width, int top, int height, int handleTop, int handleHeight, int lastFirst, IntConsumer move) {
    public boolean contains(double x, double y) {
        return x >= left && x < left + width && y >= top && y < top + height;
    }
}
