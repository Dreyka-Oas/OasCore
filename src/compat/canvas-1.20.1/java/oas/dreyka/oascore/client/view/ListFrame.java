package oas.dreyka.oascore.client.view;

/** The background of a list and the lines around it. This version has no picture for the background. */
public final class ListFrame {
    private static final int SEPARATOR = 2;

    private ListFrame() {
    }

    static void draw(Canvas canvas, int x, int y, int width, int height, int scroll) {
        canvas.fill(x, y, x + width, y + height, 0x70000000);
        separator(canvas, x, y - SEPARATOR, width);
        canvas.texture("minecraft:textures/gui/footer_separator.png", x, y + height, 0, 0, width, SEPARATOR, 32, SEPARATOR);
    }

    public static void separator(Canvas canvas, int x, int y, int width) {
        canvas.texture("minecraft:textures/gui/header_separator.png", x, y, 0, 0, width, SEPARATOR, 32, SEPARATOR);
    }
}
