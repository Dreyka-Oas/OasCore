package oas.dreyka.oascore.client.screen.widget.popup.entries;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.widget.popup.bar.Bar;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.client.screen.model.list.ListEdit;
import oas.dreyka.oascore.client.screen.widget.ShortText;
import oas.dreyka.oascore.client.view.Canvas;
import oas.dreyka.oascore.config.Numbers;

/** Draws the entries of the list panel, their remove crosses and the scrollbar. */
final class EntriesLines {
    private static final int TEXT_DROP = 4;
    private static final int CROSS_DROP = 1;
    private static final int LABEL_GAP = 2;
    private static final int COUNT_DROP = 2;
    private static final int SHORTEST_HANDLE = 8;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int RED = 0xFFFF5555;
    private static final Component UNKNOWN = Component.translatable("oascore.screen.list.unknown");
    private static final String CROSS_SPRITE = "minecraft:widget/cross_button";
    private static final String CROSS_LIT = "minecraft:widget/cross_button_highlighted";
    private static final String SCROLLER = "minecraft:widget/scroller";
    private static final String SCROLLER_BACKGROUND = "minecraft:widget/scroller_background";

    private final EntriesLayout layout;
    private final Font font;
    private final Predicate<String> unknown;
    private List<String> labelled = List.of();
    private List<ShortText> labels = List.of();

    EntriesLines(EntriesLayout layout, Font font, Predicate<String> unknown) {
        this.layout = layout;
        this.font = font;
        this.unknown = unknown;
    }

    void extract(Canvas canvas, List<String> shown, int mouseX, int mouseY) {
        List<ShortText> names = labels(font, shown);
        int hovered = layout.entryAt(mouseX, mouseY);
        int left = layout.left() + EntriesLayout.MARGIN;
        int last = Math.min(layout.first() + layout.rows(), shown.size());
        for (int index = layout.first(); index < last; index++) {
            int lineTop = layout.lineTop(index);
            canvas.text(font, names.get(index).shown(), left, lineTop + TEXT_DROP, unknown.test(shown.get(index)) ? RED : WHITE);
            String cross = index == hovered && mouseX >= layout.crossX() ? CROSS_LIT : CROSS_SPRITE;
            canvas.sprite(cross, layout.crossX(), lineTop + CROSS_DROP,
                EntriesLayout.CROSS, EntriesLayout.CROSS);
        }
        if (layout.scrolls()) {
            extractScrollbar(canvas);
        }
    }

    void extractTooltip(Canvas canvas, List<String> shown, int mouseX, int mouseY) {
        int hovered = layout.entryAt(mouseX, mouseY);
        if (hovered < 0 || mouseX >= layout.crossX()) {
            return;
        }
        if (unknown.test(shown.get(hovered))) {
            canvas.tooltip(font, List.of(UNKNOWN.getVisualOrderText()), mouseX, mouseY);
        } else {
            labels(font, shown).get(hovered).tooltip(canvas, font, mouseX, mouseY);
        }
    }

    void extractCount(Canvas canvas, String count) {
        int x = layout.right() - EntriesLayout.MARGIN - font.width(count);
        canvas.text(font, count, x, layout.boxTop() - EntriesLayout.TAIL_LINE + COUNT_DROP, ScreenTexts.GREY);
    }

    int handleHeight() {
        return Numbers.clamp((long) trackHeight() * layout.rows() / layout.count(), SHORTEST_HANDLE, trackHeight());
    }

    Optional<Bar> bar() {
        int left = layout.right() - EntriesLayout.MARGIN - EntriesLayout.SCROLLBAR_WIDTH;
        return layout.scrolls() ? Optional.of(new Bar(left, EntriesLayout.SCROLLBAR_WIDTH, trackTop(), trackHeight(),
            handleTop(), handleHeight(), layout.count() - layout.rows(), layout::scrollTo)) : Optional.empty();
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

    private void extractScrollbar(Canvas canvas) {
        int x = layout.right() - EntriesLayout.MARGIN - EntriesLayout.SCROLLBAR_WIDTH;
        canvas.sprite(SCROLLER_BACKGROUND, x, trackTop(), EntriesLayout.SCROLLBAR_WIDTH,
            trackHeight());
        canvas.sprite(SCROLLER, x, handleTop(), EntriesLayout.SCROLLBAR_WIDTH, handleHeight());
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
