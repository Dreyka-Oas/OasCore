package oas.dreyka.oascore.client.screen.widget;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class ChoiceButton extends Button {
    // The down arrow of the statistics screen, cut out of its 18x18 sprite.
    private static final Identifier ARROW = Identifier.withDefaultNamespace("statistics/sort_down");
    private static final int ARROW_SPRITE_SIZE = 18;
    private static final int ARROW_U = 4;
    private static final int ARROW_V = 6;
    private static final int ARROW_WIDTH = 11;
    private static final int ARROW_HEIGHT = 7;
    private static final int ARROW_MARGIN = 5;
    private static final int TEXT_MARGIN = ARROW_MARGIN + ARROW_WIDTH + 2;

    public ChoiceButton(int width, OnPress onPress, CreateNarration narration) {
        super(0, 0, width, 20, Component.empty(), onPress, narration);
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        extractDefaultSprite(graphics);
        extractScrollingStringOverContents(graphics.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE),
            getMessage(), TEXT_MARGIN);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, ARROW, ARROW_SPRITE_SIZE, ARROW_SPRITE_SIZE, ARROW_U, ARROW_V,
            getRight() - ARROW_MARGIN - ARROW_WIDTH, getY() + (getHeight() - ARROW_HEIGHT) / 2, ARROW_WIDTH, ARROW_HEIGHT);
    }
}
