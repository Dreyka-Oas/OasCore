package oas.dreyka.oascore.client.screen.row;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import oas.dreyka.oascore.client.screen.ScreenLayout;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.client.screen.widget.ShortText;

final class RowFace {
    private static final int NAME_COLOR = 0xFFFFFFFF;
    private static final int HOVER_FILL = ScreenTexts.HIGHLIGHT_FILL;
    private static final int RESET_GAP = 4;
    private static final int HEIGHT = OptionRow.CONTROL_HEIGHT;

    private final RowText text;
    private final Button reset;
    private ShortText name = ShortText.whole("");

    RowFace(RowText text, Button reset) {
        this.text = text;
        this.reset = reset;
    }

    void resize(int contentWidth) {
        name = text.name(ScreenLayout.nameWidth(contentWidth));
    }

    void draw(OptionRow row, GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float a) {
        Font font = Minecraft.getInstance().font;
        boolean stacked = ScreenLayout.stacks(row.getContentWidth());
        int controlsY = stacked ? row.getContentBottom() - HEIGHT : row.getContentYMiddle() - HEIGHT / 2;
        int nameY = stacked ? row.getContentY() + 1 : row.getContentYMiddle() - 4;
        if (hovered) {
            graphics.fill(row.getX(), row.getY(), row.getX() + row.getWidth(), row.getY() + row.getHeight(), HOVER_FILL);
        }
        graphics.text(font, name.shown(), row.getContentX(), nameY, NAME_COLOR);
        int controlsX = stacked ? row.getContentX() : row.getContentRight() - ScreenLayout.CONTROLS_WIDTH;
        row.placeControls(controlsX, controlsY, row.getContentRight() - HEIGHT - RESET_GAP - controlsX);
        reset.setPosition(row.getContentRight() - HEIGHT, controlsY);
        for (AbstractWidget widget : row.widgets()) {
            widget.extractRenderState(graphics, mouseX, mouseY, a);
        }
        int nameRight = row.getContentX() + ScreenLayout.nameWidth(row.getContentWidth());
        boolean overName = stacked ? mouseY < controlsY : mouseX < nameRight;
        if (hovered && overName) {
            graphics.setTooltipForNextFrame(font, text.tooltip(row.option()), mouseX, mouseY);
        }
    }
}
