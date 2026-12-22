package oas.dreyka.oascore.client.screen.widget.popup.entries;

import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.client.screen.widget.ShortText;
import oas.dreyka.oascore.client.view.Canvas;

/** The lines under the box of the list panel: suggested ids, or why an entry was refused. */
final class EntriesTail {
    static final int MOST_REFUSAL_LINES = 3;
    private static final int TEXT_DROP = 2;
    private static final int RED = 0xFFFF5555;
    private static final int YELLOW = 0xFFFFFF55;

    private final Font font;
    private List<String> suggestions = List.of();
    private Optional<Refusal> refusal = Optional.empty();
    private List<FormattedCharSequence> refusalLines = List.of();
    private int selected = -1;
    private boolean keyboardPick;
    private int pointerX = -1;
    private int pointerY = -1;

    EntriesTail(Font font) {
        this.font = font;
    }

    Font font() {
        return font;
    }

    void suggest(List<String> matching) {
        clearRefusal();
        suggestions = matching;
        selected = -1;
        keyboardPick = false;
    }

    void keepRefusal(EntriesTail previous) {
        refusal = previous.refusal;
        refusalLines = previous.refusalLines;
    }

    void clearRefusal() {
        refusal = Optional.empty();
        refusalLines = List.of();
    }

    void refuse(Optional<Refusal> reason, Component text, int width) {
        refusal = reason;
        List<FormattedCharSequence> lines = font.split(text, width);
        refusalLines = lines.subList(0, Math.min(lines.size(), MOST_REFUSAL_LINES));
    }

    Optional<Refusal> refusal() {
        return refusal;
    }

    int lines() {
        return refusalLines.isEmpty() ? suggestions.size() : refusalLines.size();
    }

    boolean isChoosing() {
        return !suggestions.isEmpty() && refusalLines.isEmpty();
    }

    Optional<String> keyboardChoice() {
        return isChoosing() && keyboardPick && selected >= 0 ? Optional.of(suggestions.get(selected)) : Optional.empty();
    }

    void selectNext() {
        selected = (selected + 1) % suggestions.size();
        keyboardPick = true;
    }

    void selectPrevious() {
        selected = (selected <= 0 ? suggestions.size() : selected) - 1;
        keyboardPick = true;
    }

    Optional<String> suggestionOnLine(int line) {
        boolean shown = refusalLines.isEmpty() && line >= 0 && line < suggestions.size();
        return shown ? Optional.of(suggestions.get(line)) : Optional.empty();
    }

    void extract(Canvas canvas, EntriesLayout layout, int mouseX, int mouseY) {
        int left = layout.left() + EntriesLayout.MARGIN;
        int width = layout.width() - 2 * EntriesLayout.MARGIN;
        if (!refusalLines.isEmpty()) {
            for (int index = 0; index < refusalLines.size(); index++) {
                canvas.text(font, refusalLines.get(index), left, lineTop(layout, index), RED);
            }
            return;
        }
        boolean pointed = suggestionOnLine(layout.tailLineAt(mouseX, mouseY)).isPresent();
        if ((mouseX != pointerX || mouseY != pointerY) && pointed) {
            selected = layout.tailLineAt(mouseX, mouseY);
            keyboardPick = false;
        }
        pointerX = mouseX;
        pointerY = mouseY;
        for (int index = 0; index < suggestions.size(); index++) {
            String id = ShortText.of(font, suggestions.get(index), width).shown();
            canvas.text(font, id, left, lineTop(layout, index), index == selected ? YELLOW : ScreenTexts.GREY);
        }
    }

    private static int lineTop(EntriesLayout layout, int index) {
        return layout.tailTop() + index * EntriesLayout.TAIL_LINE + TEXT_DROP;
    }
}
