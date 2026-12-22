package oas.dreyka.oascore.client.screen.widget;

import java.util.List;
import java.util.function.ToIntFunction;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import oas.dreyka.oascore.client.view.Canvas;

/** A text cut to a width with an ellipsis. */
public final class ShortText {
    private static final String ELLIPSIS = "...";
    private static final int TOOLTIP_WIDTH = 220;

    private final String shown;
    private final String full;
    private List<FormattedCharSequence> lines = List.of();

    private ShortText(String shown, String full) {
        this.shown = shown;
        this.full = full;
    }

    public static ShortText whole(String text) {
        return new ShortText(text, text);
    }

    public static ShortText hidden(String text) {
        return new ShortText("", text);
    }

    public static ShortText of(Font font, String text, int width) {
        return of(font::width, text, "", width);
    }

    public static ShortText of(Font font, String text, String kept, int width) {
        return of(font::width, text, kept, width);
    }

    public static ShortText of(ToIntFunction<String> measure, String text, String kept, int width) {
        if (measure.applyAsInt(text + kept) <= width) {
            return whole(text + kept);
        }
        int room = width - measure.applyAsInt(kept) - measure.applyAsInt(ELLIPSIS);
        int end = text.length();
        while (end > 0 && measure.applyAsInt(text.substring(0, end)) > room) {
            end--;
        }
        String shown = end > 0 ? text.substring(0, end).stripTrailing() + ELLIPSIS + kept : kept.strip();
        return new ShortText(shown, text + kept);
    }

    public String shown() {
        return shown;
    }

    public String full() {
        return full;
    }

    public boolean isCut() {
        return !shown.equals(full);
    }

    public void tooltip(Canvas canvas, Font font, int mouseX, int mouseY) {
        if (!isCut()) {
            return;
        }
        if (lines.isEmpty()) {
            lines = font.split(Component.literal(full), TOOLTIP_WIDTH);
        }
        canvas.tooltip(font, lines, mouseX, mouseY);
    }
}
