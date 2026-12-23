package oas.dreyka.oascore.client.screen.widget.popup.grid;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.client.screen.widget.ShortText;
import oas.dreyka.oascore.client.screen.widget.popup.grid.catalog.GridEntry;
import oas.dreyka.oascore.client.view.Canvas;

/** Draws the popup with the grid of icons. */
final class GridPainter {
    private static final int FRAME_INSET = 4;
    private static final int ICON_INSET = 2;
    private static final int CELL_BORDER = 1;
    private static final int LETTERS_DROP = 6;
    private static final int TEXT_DROP = 2;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int VEIL = 0xE6000000;
    private static final String CROSS_SPRITE = "minecraft:widget/cross_button";
    private static final String CROSS_LIT = "minecraft:widget/cross_button_highlighted";
    private static final int RED = 0xFFFF5555;
    private static final int CHOSEN_EDGE = 0xFF55FF55;
    private static final int CHOSEN_FILL = 0xFF1F5F1F;
    private static final int CELL_FILL = 0xFF2B2B2B;
    private static final int POINTED_FILL = 0xFF6A6A6A;
    private static final String SCROLLER = "minecraft:widget/scroller";
    private static final String SCROLLER_TRACK = "minecraft:widget/scroller_background";
    private static final Component UNKNOWN = Component.translatable("oascore.screen.list.unknown");
    private static final Component NOTHING = Component.translatable("oascore.screen.grid.nothing");
    private static final Component HELP = Component.translatable("oascore.screen.grid.help");

    private final GridLayout layout;
    private final Font font;

    GridPainter(GridLayout layout, Font font) {
        this.font = font;
        this.layout = layout;
    }

    /** The screen behind is darkened so only the window can be read. */
    void frame(Canvas canvas) {
        canvas.fill(0, 0, layout.screenWidth(), layout.screenHeight(), VEIL);
        canvas.frame(layout.left() + FRAME_INSET, layout.top() + FRAME_INSET,
            layout.width() - 2 * FRAME_INSET, layout.height() - 2 * FRAME_INSET);
    }

    void title(Canvas canvas, Component title, String count, boolean onCross) {
        canvas.sprite(onCross ? CROSS_LIT : CROSS_SPRITE, layout.crossLeft(), layout.crossTop(), GridLayout.CROSS, GridLayout.CROSS);
        int countX = layout.crossLeft() - GridLayout.GAP - font.width(count);
        canvas.text(font, count, countX, layout.titleTop(), ScreenTexts.GREY);
        int room = countX - layout.contentLeft() - GridLayout.GAP;
        canvas.text(font, ShortText.of(font, title.getString(), room).shown(), layout.contentLeft(), layout.titleTop(), WHITE);
    }

    void cells(Canvas canvas, List<GridEntry> shown, Set<String> chosen, int pointed) {
        if (shown.isEmpty()) {
            canvas.centered(font, NOTHING, layout.left() + layout.width() / 2, layout.cellsTop() + LETTERS_DROP, ScreenTexts.GREY);
        }
        for (int index = layout.scroll().firstShown(); index < layout.scroll().endShown(); index++) {
            cell(canvas, shown.get(index), index, new Look(chosen.contains(shown.get(index).id()), index == pointed));
        }
        if (layout.scroll().barShown()) {
            canvas.sprite(SCROLLER_TRACK, layout.scroll().barX(), layout.cellsTop(), GridScroll.BAR_WIDTH, layout.cellsHeight());
            canvas.sprite(SCROLLER, layout.scroll().barX(), layout.scroll().handleTop(), GridScroll.BAR_WIDTH, layout.scroll().handleHeight());
        }
    }

    private void cell(Canvas canvas, GridEntry entry, int index, Look look) {
        boolean chosen = look.chosen();
        int left = layout.cellX(index) + CELL_BORDER;
        int top = layout.cellY(index) + CELL_BORDER;
        int right = left + GridLayout.CELL - 2 * CELL_BORDER;
        int bottom = top + GridLayout.CELL - 2 * CELL_BORDER;
        if (chosen) {
            canvas.fill(left - CELL_BORDER, top - CELL_BORDER, right + CELL_BORDER, bottom + CELL_BORDER, CHOSEN_EDGE);
        }
        canvas.fill(left, top, right, bottom, look.pointed() ? POINTED_FILL : chosen ? CHOSEN_FILL : CELL_FILL);
        if (entry.icon().isEmpty()) {
            canvas.centered(font, entry.letters(), (left + right) / 2, layout.cellY(index) + LETTERS_DROP,
                entry.known() ? WHITE : RED);
        } else {
            canvas.item(entry.icon(), layout.cellX(index) + ICON_INSET, layout.cellY(index) + ICON_INSET);
        }
    }

    void message(Canvas canvas, Component refusal) {
        boolean refused = !refusal.getString().isEmpty();
        String text = ShortText.of(font, (refused ? refusal : HELP).getString(), layout.contentWidth()).shown();
        canvas.text(font, text, layout.contentLeft(), layout.messageTop() + TEXT_DROP, refused ? RED : ScreenTexts.GREY);
    }

    void tooltip(Canvas canvas, GridEntry entry, int mouseX, int mouseY) {
        List<FormattedCharSequence> lines = new ArrayList<>();
        lines.add(entry.name().getVisualOrderText());
        Component second = entry.known() ? Component.literal(entry.id()) : UNKNOWN;
        lines.add(second.copy().withStyle(style -> style.withColor(ScreenTexts.GREY_RGB)).getVisualOrderText());
        canvas.tooltip(font, lines, mouseX, mouseY);
    }

    private record Look(boolean chosen, boolean pointed) {
    }
}
