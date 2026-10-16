package oas.dreyka.oascore.client.screen.widget.popup;

import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import oas.dreyka.oascore.client.screen.widget.ShortText;

final class ChoicePainter {
    private static final int FRAME_INSET = 4;
    private static final int TEXT_MARGIN = 6;
    private static final int HOVER = 0x33FFFFFF;
    private static final int TEXT = 0xFFFFFFFF;
    private static final int CURRENT_TEXT = 0xFFFFFF55;
    private static final Identifier SCROLLER = Identifier.withDefaultNamespace("widget/scroller");
    private static final Identifier SCROLLER_BACKGROUND = Identifier.withDefaultNamespace("widget/scroller_background");
    private static final Identifier CHECKMARK = Identifier.withDefaultNamespace("icon/checkmark");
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

    void paint(GuiGraphicsExtractor graphics, Font font, int mouseX, int mouseY) {
        TooltipRenderUtil.extractTooltipBackground(graphics, anchor.getX() + FRAME_INSET, window.top() + FRAME_INSET,
            anchor.getWidth() - 2 * FRAME_INSET, window.height() - 2 * FRAME_INSET, null);
        int textRight = window.textRight();
        List<ShortText> shown = labels(font);
        window.drawnRows().forEach(index -> {
            int itemTop = window.rowTop(index);
            if (index == window.highlighted()) {
                graphics.fill(anchor.getX() + 2, itemTop, textRight, itemTop + ChoiceWindow.ITEM_HEIGHT, HOVER);
            }
            boolean current = index == selected;
            graphics.text(font, shown.get(index).shown(), anchor.getX() + TEXT_MARGIN, itemTop + 3, current ? CURRENT_TEXT : TEXT);
            if (current) {
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, CHECKMARK, textRight - CHECKMARK_WIDTH - 3,
                    itemTop + (ChoiceWindow.ITEM_HEIGHT - CHECKMARK_HEIGHT) / 2, CHECKMARK_WIDTH, CHECKMARK_HEIGHT);
            }
        });
        if (window.scrolls()) {
            scrollbar(graphics);
        }
        int hovered = window.indexAt(mouseX, mouseY);
        if (hovered >= 0) {
            shown.get(hovered).tooltip(graphics, font, mouseX, mouseY);
        }
    }

    private void scrollbar(GuiGraphicsExtractor graphics) {
        int rows = window.rows();
        int size = window.size();
        int trackTop = window.top() + ChoiceWindow.PADDING;
        int trackHeight = rows * ChoiceWindow.ITEM_HEIGHT;
        int handleHeight = Math.clamp((long) trackHeight * rows / size, 8, trackHeight);
        int handleTop = trackTop + (trackHeight - handleHeight) * window.first() / Math.max(size - rows, 1);
        int x = window.scrollbarX();
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SCROLLER_BACKGROUND, x, trackTop, ChoiceWindow.SCROLLBAR_WIDTH, trackHeight);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SCROLLER, x, handleTop, ChoiceWindow.SCROLLBAR_WIDTH, handleHeight);
    }

    private List<ShortText> labels(Font font) {
        if (labels.isEmpty()) {
            int checkRoom = CHECKMARK_WIDTH + 6;
            int width = anchor.getWidth() - 2 * TEXT_MARGIN - checkRoom - (window.scrolls() ? ChoiceWindow.SCROLLBAR_WIDTH : 0);
            labels = names.stream().map(name -> ShortText.of(font, name.getString(), width)).toList();
        }
        return labels;
    }
}
