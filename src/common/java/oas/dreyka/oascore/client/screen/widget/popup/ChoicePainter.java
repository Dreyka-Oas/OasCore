package oas.dreyka.oascore.client.screen.widget.popup;

import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.widget.popup.bar.Bar;
import oas.dreyka.oascore.client.screen.widget.ShortText;
import oas.dreyka.oascore.client.view.Canvas;

/** Draws the popup of choices. */
final class ChoicePainter {
    private static final int FRAME_INSET = 4;
    private static final int TEXT_MARGIN = 6;
    private static final int HOVER_INSET = 2;
    private static final int TEXT_DROP = 3;
    private static final int CHECKMARK_MARGIN = 3;
    private static final int CHECKMARK_ROOM = 6;
    private static final int HOVER = 0x33FFFFFF;
    private static final int TEXT = 0xFFFFFFFF;
    private static final int CURRENT_TEXT = 0xFFFFFF55;
    private static final String SCROLLER = "minecraft:widget/scroller";
    private static final String SCROLLER_BACKGROUND = "minecraft:widget/scroller_background";
    private static final String CHECKMARK = "minecraft:icon/checkmark";
    private static final int CHECKMARK_WIDTH = 9;
    private static final int CHECKMARK_HEIGHT = 8;

    private final AbstractWidget anchor;
    private final List<Component> names;
    private final int selected;
    private final ChoiceWindow window;
    private List<ShortText> labels = List.of();

    ChoicePainter(AbstractWidget anchor, List<Component> names, int selected, ChoiceWindow window) {
        this.anchor = anchor;
        this.names = names;
        this.selected = selected;
        this.window = window;
    }

    void paint(Canvas canvas, Font font, int mouseX, int mouseY) {
        canvas.frame(anchor.getX() + FRAME_INSET, window.top() + FRAME_INSET,
            anchor.getWidth() - 2 * FRAME_INSET, window.height() - 2 * FRAME_INSET);
        int textRight = window.textRight();
        List<ShortText> shown = labels(font);
        window.drawnRows().forEach(index -> {
            int itemTop = window.rowTop(index);
            if (index == window.highlighted()) {
                canvas.fill(anchor.getX() + HOVER_INSET, itemTop, textRight, itemTop + ChoiceWindow.ITEM_HEIGHT, HOVER);
            }
            boolean current = index == selected;
            canvas.text(font, shown.get(index).shown(), anchor.getX() + TEXT_MARGIN, itemTop + TEXT_DROP, current ? CURRENT_TEXT : TEXT);
            if (current) {
                canvas.sprite(CHECKMARK, textRight - CHECKMARK_WIDTH - CHECKMARK_MARGIN,
                    itemTop + (ChoiceWindow.ITEM_HEIGHT - CHECKMARK_HEIGHT) / 2, CHECKMARK_WIDTH, CHECKMARK_HEIGHT);
            }
        });
        window.bar().ifPresent(bar -> scrollbar(canvas, bar));
        int hovered = window.indexAt(mouseX, mouseY);
        if (hovered >= 0) {
            shown.get(hovered).tooltip(canvas, font, mouseX, mouseY);
        }
    }

    private void scrollbar(Canvas canvas, Bar bar) {
        canvas.sprite(SCROLLER_BACKGROUND, bar.left(), bar.top(), bar.width(), bar.height());
        canvas.sprite(SCROLLER, bar.left(), bar.handleTop(), bar.width(), bar.handleHeight());
    }

    private List<ShortText> labels(Font font) {
        if (labels.isEmpty()) {
            int checkRoom = CHECKMARK_WIDTH + CHECKMARK_ROOM;
            int width = anchor.getWidth() - 2 * TEXT_MARGIN - checkRoom - (window.scrolls() ? ChoiceWindow.SCROLLBAR_WIDTH : 0);
            labels = names.stream().map(name -> ShortText.of(font, name.getString(), width)).toList();
        }
        return labels;
    }
}
