package oas.dreyka.oascore.client.screen.widget;

import java.util.function.Supplier;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.ScreenLayout;
import oas.dreyka.oascore.client.view.ButtonPress;
import oas.dreyka.oascore.client.view.Canvas;
import oas.dreyka.oascore.client.view.TextButton;

/** A button with an arrow on its right: it opens a panel. */
public final class ChoiceButton extends TextButton {
    private static final String ARROW = "minecraft:statistics/sort_down";
    private static final int ARROW_SPRITE_SIZE = 18;
    private static final int ARROW_U = 4;
    private static final int ARROW_V = 6;
    private static final int ARROW_WIDTH = 11;
    private static final int ARROW_HEIGHT = 7;
    private static final int ARROW_MARGIN = 5;
    private static final int TEXT_MARGIN = ARROW_MARGIN + ARROW_WIDTH + 2;

    public ChoiceButton(int width, Runnable open, Supplier<Component> narration) {
        super(width, ScreenLayout.WIDGET_HEIGHT, CommonComponents.EMPTY, new ButtonPress(open, narration));
    }

    @Override
    protected int marginLeft() {
        return TEXT_MARGIN;
    }

    @Override
    protected int marginRight() {
        return TEXT_MARGIN;
    }

    @Override
    protected void paintOver(Canvas canvas) {
        canvas.spritePart(ARROW, ARROW_SPRITE_SIZE, ARROW_SPRITE_SIZE, ARROW_U, ARROW_V,
            getX() + getWidth() - ARROW_MARGIN - ARROW_WIDTH, getY() + (getHeight() - ARROW_HEIGHT) / 2, ARROW_WIDTH, ARROW_HEIGHT);
    }
}
