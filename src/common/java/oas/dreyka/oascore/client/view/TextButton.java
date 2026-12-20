package oas.dreyka.oascore.client.view;

import java.util.function.Supplier;
import net.minecraft.network.chat.Component;

/** A button with its message on it. */
public class TextButton extends ViewButton {
    private static final int MARGIN = 2;
    private static final int ACTIVE_COLOR = 0xFFFFFFFF;
    private static final int INACTIVE_COLOR = 0xFFA0A0A0;

    public TextButton(int width, int height, Component message, Runnable action) {
        this(width, height, message, action, () -> message);
    }

    public TextButton(int width, int height, Component message, Runnable action, Supplier<Component> narration) {
        super(width, height, message, action, narration);
    }

    @Override
    protected final void paint(Canvas canvas, int mouseX, int mouseY) {
        canvas.button(getX(), getY(), getWidth(), getHeight(), active, isLit());
        int right = getX() + getWidth();
        Labels.centered(canvas, getMessage(), getX() + marginLeft(), right - marginRight(), getY(), getHeight(),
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
}
