package oas.dreyka.oascore.client.view;

import net.minecraft.client.Minecraft;

/** The background of a list and the lines around it. */
public final class ListFrame {
    private static final int SEPARATOR = 2;

    private ListFrame() {
    }

    public static void draw(Canvas canvas, int x, int y, int width, int height, int scroll) {
        boolean inWorld = Minecraft.getInstance().level != null;
        canvas.texture(inWorld ? "minecraft:textures/gui/inworld_menu_list_background.png"
            : "minecraft:textures/gui/menu_list_background.png", x, y, x + width, y + height + scroll, width, height, 32, 32);
        separator(canvas, x, y - SEPARATOR, width);
        canvas.texture(inWorld ? "minecraft:textures/gui/inworld_footer_separator.png"
            : "minecraft:textures/gui/footer_separator.png", x, y + height, 0, 0, width, SEPARATOR, 32, SEPARATOR);
    }

    public static void separator(Canvas canvas, int x, int y, int width) {
        canvas.texture(Minecraft.getInstance().level != null ? "minecraft:textures/gui/inworld_header_separator.png"
            : "minecraft:textures/gui/header_separator.png", x, y, 0, 0, width, SEPARATOR, 32, SEPARATOR);
    }
}
