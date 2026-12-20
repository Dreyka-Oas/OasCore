package oas.dreyka.oascore.client.view;

import java.util.function.Supplier;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

/** A square button with a picture on it, its message is in the tooltip. */
public final class IconButton extends ViewButton {
    private final String sprite;
    private final int iconSize;

    public IconButton(int size, String sprite, int iconSize, Component message, Runnable action, Supplier<Component> narration) {
        super(size, size, message, action, narration);
        this.sprite = sprite;
        this.iconSize = iconSize;
        setTooltip(Tooltip.create(message));
    }

    @Override
    protected void paint(Canvas canvas, int mouseX, int mouseY) {
        canvas.button(getX(), getY(), getWidth(), getHeight(), active, isLit());
        canvas.sprite(sprite, getX() + (getWidth() - iconSize) / 2, getY() + (getHeight() - iconSize) / 2, iconSize, iconSize);
    }
}
