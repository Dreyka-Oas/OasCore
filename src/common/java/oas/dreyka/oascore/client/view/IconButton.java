package oas.dreyka.oascore.client.view;

import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

/** A square button with a picture on it, its message is in the tooltip. */
public final class IconButton extends ViewButton {
    private final String sprite;
    private final int iconSize;

    public IconButton(int size, Icon icon, Component message, ButtonPress press) {
        super(size, size, message, press);
        this.sprite = icon.sprite();
        this.iconSize = icon.size();
        setTooltip(Tooltip.create(message));
    }

    @Override
    protected void paint(Canvas canvas, int mouseX, int mouseY) {
        canvas.button(getX(), getY(), getWidth(), getHeight(), active, isLit());
        canvas.sprite(sprite, getX() + (getWidth() - iconSize) / 2, getY() + (getHeight() - iconSize) / 2, iconSize, iconSize);
    }

    /** The picture drawn in the middle of the button and its side in pixels. */
    public record Icon(String sprite, int size) {
    }
}
