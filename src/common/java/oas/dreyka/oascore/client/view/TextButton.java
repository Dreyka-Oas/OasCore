package oas.dreyka.oascore.client.view;

import java.util.concurrent.TimeUnit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.Component;

/** A button with its message on it. A message too long for its place slides from end to end, as in the game. */
public class TextButton extends ViewButton {
    private static final int MARGIN = 2;
    private static final int ACTIVE_COLOR = 0xFFFFFFFF;
    private static final int INACTIVE_COLOR = 0xFFA0A0A0;
    private static final double SHORTEST_SLIDE_SECONDS = 3;
    private static final double SECONDS_PER_PIXEL = 0.5;
    private static final double NANOS_PER_SECOND = TimeUnit.SECONDS.toNanos(1);

    public TextButton(int width, int height, Component message, ButtonPress press) {
        super(width, height, message, press);
    }

    @Override
    protected final void paint(Canvas canvas, int mouseX, int mouseY) {
        canvas.button(getX(), getY(), getWidth(), getHeight(), active, isLit());
        int right = getX() + getWidth();
        int left = getX() + marginLeft();
        centered(canvas, getMessage(), new ScreenRectangle(left, getY(), right - marginRight() - left, getHeight()),
            active ? ACTIVE_COLOR : INACTIVE_COLOR);
        paintOver(canvas);
    }

    protected int marginLeft() {
        return MARGIN;
    }

    protected int marginRight() {
        return MARGIN;
    }

    protected void paintOver(Canvas canvas) {
    }

    private static void centered(Canvas canvas, Component text, ScreenRectangle box, int color) {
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
