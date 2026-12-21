package oas.dreyka.oascore.client.view;

/** The background of a list and the lines around it. This version has no picture for the background. */
public final class ListFrame {
    private static final int SEPARATOR = 2;
    private static final int SEPARATOR_TEXTURE_WIDTH = 32;
    private static final int BACKGROUND = 0x70000000;
    private static final String FOOTER = "minecraft:textures/gui/footer_separator.png";
    private static final String HEADER = "minecraft:textures/gui/header_separator.png";

    private ListFrame() {
    }

    public static void draw(Canvas canvas, int x, int y, int width, int height, int scroll) {
        canvas.fill(x, y, x + width, y + height, BACKGROUND);
        separator(canvas, x, y - SEPARATOR, width);
        canvas.texture(FOOTER, x, y + height, 0, 0, width, SEPARATOR, SEPARATOR_TEXTURE_WIDTH, SEPARATOR);
    }

    public static void separator(Canvas canvas, int x, int y, int width) {
        canvas.texture(HEADER, x, y, 0, 0, width, SEPARATOR, SEPARATOR_TEXTURE_WIDTH, SEPARATOR);
    }
}
