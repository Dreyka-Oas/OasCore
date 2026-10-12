package oas.dreyka.oascore.client.screen.widget.popup.entries;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.client.screen.model.ListEdit;
import oas.dreyka.oascore.client.screen.widget.ShortText;

final class EntriesLines {
    private static final int TEXT_DROP = 4;
    private static final int CROSS_DROP = 1;
    private static final int LABEL_GAP = 2;
    private static final int COUNT_DROP = 2;
    private static final int SHORTEST_HANDLE = 8;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int RED = 0xFFFF5555;
    private static final Component UNKNOWN = Component.translatable("oascore.screen.list.unknown");
    private static final Identifier CROSS_SPRITE = Identifier.withDefaultNamespace("widget/cross_button");
    private static final Identifier CROSS_LIT = Identifier.withDefaultNamespace("widget/cross_button_highlighted");
    private static final Identifier SCROLLER = Identifier.withDefaultNamespace("widget/scroller");
    private static final Identifier SCROLLER_BACKGROUND = Identifier.withDefaultNamespace("widget/scroller_background");

    private final EntriesLayout layout;
    private final Predicate<String> unknown;
    private List<String> labelled = List.of();
    private List<ShortText> labels = List.of();

    EntriesLines(EntriesLayout layout, Predicate<String> unknown) {
        this.layout = layout;
        this.unknown = unknown;
    }

    void extract(GuiGraphicsExtractor graphics, Font font, List<String> shown, int mouseX, int mouseY) {
        List<ShortText> names = labels(font, shown);
        int hovered = layout.entryAt(mouseX, mouseY);
        int left = layout.left() + EntriesLayout.MARGIN;
        int last = Math.min(layout.first() + layout.rows(), shown.size());
        for (int index = layout.first(); index < last; index++) {
            int lineTop = layout.lineTop(index);
            graphics.text(font, names.get(index).shown(), left, lineTop + TEXT_DROP, unknown.test(shown.get(index)) ? RED : WHITE);
            Identifier cross = index == hovered && mouseX >= layout.crossX() ? CROSS_LIT : CROSS_SPRITE;
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, cross, layout.crossX(), lineTop + CROSS_DROP,
                EntriesLayout.CROSS, EntriesLayout.CROSS);
        }
        if (layout.scrolls()) {
            extractScrollbar(graphics);
        }
    }

    void extractTooltip(GuiGraphicsExtractor graphics, Font font, List<String> shown, int mouseX, int mouseY) {
        int hovered = layout.entryAt(mouseX, mouseY);
        if (hovered < 0 || mouseX >= layout.crossX()) {
            return;
        }
        if (unknown.test(shown.get(hovered))) {
            graphics.setTooltipForNextFrame(font, UNKNOWN, mouseX, mouseY);
        } else {
            labels(font, shown).get(hovered).tooltip(graphics, font, mouseX, mouseY);
        }
    }

    void extractCount(GuiGraphicsExtractor graphics, Font font, String count) {
        int x = layout.right() - EntriesLayout.MARGIN - font.width(count);
        graphics.text(font, count, x, layout.boxTop() - EntriesLayout.TAIL_LINE + COUNT_DROP, ScreenTexts.GREY);
    }

    int handleHeight() {
        return Math.clamp((long) trackHeight() * layout.rows() / layout.count(), SHORTEST_HANDLE, trackHeight());
    }

    int handleTop() {
        int scrollRange = Math.max(layout.count() - layout.rows(), 1);
        return trackTop() + (trackHeight() - handleHeight()) * layout.first() / scrollRange;
    }

    private int trackTop() {
        return layout.top() + EntriesLayout.PADDING;
    }

    private int trackHeight() {
        return layout.rows() * EntriesLayout.LINE;
    }

    private void extractScrollbar(GuiGraphicsExtractor graphics) {
        int x = layout.right() - EntriesLayout.MARGIN - EntriesLayout.SCROLLBAR_WIDTH;
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SCROLLER_BACKGROUND, x, trackTop(), EntriesLayout.SCROLLBAR_WIDTH,
            trackHeight());
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SCROLLER, x, handleTop(), EntriesLayout.SCROLLBAR_WIDTH, handleHeight());
    }

    private List<ShortText> labels(Font font, List<String> shown) {
        if (shown != labelled) {
            int width = layout.crossX() - layout.left() - EntriesLayout.MARGIN - LABEL_GAP;
            labels = shown.stream().map(entry -> ShortText.of(font, ListEdit.shortName(entry), width)).toList();
            labelled = shown;
        }
        return labels;
    }
}
