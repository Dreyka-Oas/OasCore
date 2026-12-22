package oas.dreyka.oascore.client.screen.row;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import oas.dreyka.oascore.client.screen.ScreenLayout;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.client.screen.widget.ShortText;
import oas.dreyka.oascore.client.view.Canvas;
import oas.dreyka.oascore.client.view.IconButton;

/** Places and draws the name, the controls and the reset button of a row. */
final class RowFace {
    private static final int NAME_COLOR = 0xFFFFFFFF;
    private static final int HOVER_FILL = ScreenTexts.HIGHLIGHT_FILL;
    private static final int RESET_GAP = 4;
    private static final int HEIGHT = OptionRow.CONTROL_HEIGHT;

    private final RowText text;
    private final IconButton reset;
    private ShortText name = ShortText.whole("");

    RowFace(RowText text, IconButton reset) {
        this.text = text;
        this.reset = reset;
    }

    void resize(OptionRow row) {
        name = text.name(ScreenLayout.nameWidth(row.contentWidth(), controlsWidth(row)));
    }

    void place(OptionRow row) {
        boolean stacked = ScreenLayout.stacks(row.contentWidth());
        int controlsX = stacked ? row.left() : row.right() - controlsWidth(row);
        int controlsY = controlsY(row, stacked);
        row.placeControls(controlsX, controlsY, row.right() - HEIGHT - RESET_GAP - controlsX);
        reset.setPosition(row.right() - HEIGHT, controlsY);
    }

    private static int controlsWidth(OptionRow row) {
        return ScreenLayout.controlsWidth(row.contentWidth(), row.controlsWidth() + HEIGHT + RESET_GAP);
    }

    private static int controlsY(OptionRow row, boolean stacked) {
        return stacked ? row.bottom() - HEIGHT : row.middle() - HEIGHT / 2;
    }

    void highlight(OptionRow row, Canvas canvas) {
        canvas.fill(row.x(), row.y(), row.x() + row.width(), row.y() + row.height(), HOVER_FILL);
    }

    void draw(OptionRow row, Canvas canvas, int mouseX, int mouseY) {
        boolean stacked = ScreenLayout.stacks(row.contentWidth());
        int nameY = stacked ? row.top() + 1 : row.middle() - ScreenTexts.TEXT_HALF_HEIGHT;
        canvas.text(Minecraft.getInstance().font, name.shown(), row.left(), nameY, NAME_COLOR);
        for (AbstractWidget widget : row.widgets()) {
            canvas.draw(widget, mouseX, mouseY);
        }
    }

    void tooltip(OptionRow row, Canvas canvas, int mouseX, int mouseY) {
        boolean stacked = ScreenLayout.stacks(row.contentWidth());
        int nameRight = row.left() + ScreenLayout.nameWidth(row.contentWidth(), controlsWidth(row));
        boolean overName = stacked ? mouseY < controlsY(row, true) : mouseX < nameRight;
        if (overName) {
            canvas.tooltip(Minecraft.getInstance().font, text.tooltip(row.option()), mouseX, mouseY);
        }
    }
}
