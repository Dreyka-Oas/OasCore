package oas.dreyka.oascore.client.view;

import java.util.concurrent.TimeUnit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.Component;

/** Text on a button. One too long for its place slides from end to end, as in the game. */
final class Labels {
    private static final double SHORTEST_SLIDE_SECONDS = 3;
    private static final double SECONDS_PER_PIXEL = 0.5;
    private static final double NANOS_PER_SECOND = TimeUnit.SECONDS.toNanos(1);

    private Labels() {
    }

    static void centered(Canvas canvas, Component text, ScreenRectangle box, int color) {
        Font font = Minecraft.getInstance().font;
        int left = box.left();
        int right = box.right();
        int top = box.top();
        int height = box.height();
        int y = top + (height - font.lineHeight) / 2 + 1;
        int tooWide = font.width(text) - (right - left);
        if (tooWide <= 0) {
            canvas.centered(font, text, (left + right) / 2, y, color);
            return;
        }
        double seconds = System.nanoTime() / NANOS_PER_SECOND;
        double period = Math.max(tooWide * SECONDS_PER_PIXEL, SHORTEST_SLIDE_SECONDS);
        double shown = Math.sin(Math.PI / 2 * Math.cos(2 * Math.PI * seconds / period)) / 2 + 0.5;
        canvas.clip(left, top, right, top + height);
        canvas.text(font, text, left - (int) (shown * tooWide), y, color);
        canvas.unclip();
    }
}
