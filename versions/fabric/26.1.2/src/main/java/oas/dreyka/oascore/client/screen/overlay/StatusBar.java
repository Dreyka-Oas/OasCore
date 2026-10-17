package oas.dreyka.oascore.client.screen.overlay;

import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import oas.dreyka.oascore.client.screen.ScreenContent;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.client.screen.model.Remembered;
import oas.dreyka.oascore.client.screen.model.StatusLine;
import oas.dreyka.oascore.client.screen.widget.ShortText;

final class StatusBar {
    private static final int STATUS_COLOR = ScreenTexts.GREY;
    private static final int REFUSAL_COLOR = 0xFFFF5555;
    private static final int MARGIN = 8;

    private final ScreenContent content;
    private static final int LINE_GAP = 1;
    private static final int TOOLTIP_WIDTH = 220;

    private final Remembered<Shown, Wrapped> text = new Remembered<>(StatusBar::wrap);
    private Optional<Component> refusal = Optional.empty();
    private Wrapped shown = new Wrapped("", "", ShortText.whole(""));
    private int width;
    private boolean nothingShown;

    StatusBar(ScreenContent content) {
        this.content = content;
    }

    void layout(int width, boolean nothingShown) {
        this.width = width;
        this.nothingShown = nothingShown;
        update();
    }

    void show(Component line) {
        refusal = Optional.of(line);
        update();
    }

    void clear() {
        refusal = Optional.empty();
        update();
    }

    boolean showsRefusal() {
        return refusal.isPresent();
    }

    void tick() {
        content.tick();
        update();
    }

    String text() {
        return shown.full();
    }

    private void update() {
        StatusLine status = content.status(refusal.isPresent(), nothingShown);
        shown = text.get(new Shown(status, refusal, width - 2 * MARGIN));
    }

    void extract(GuiGraphicsExtractor graphics, Font font, int y, int mouseX, int mouseY) {
        int color = refusal.isPresent() ? REFUSAL_COLOR : STATUS_COLOR;
        int secondY = y + font.lineHeight + LINE_GAP;
        graphics.centeredText(font, shown.first(), width / 2, y, color);
        graphics.centeredText(font, shown.second().shown(), width / 2, secondY, color);
        if (shown.second().isCut() && mouseY >= y - 1 && mouseY < secondY + font.lineHeight) {
            graphics.setTooltipForNextFrame(font, font.split(Component.literal(shown.full()), TOOLTIP_WIDTH), mouseX, mouseY);
        }
    }

    private static Wrapped wrap(Shown line) {
        Component full = switch (line.status()) {
            case NONE -> Component.empty();
            case REFUSAL -> line.refusal().orElseThrow();
            case LOADING, NO_ANSWER, NO_MODS, NO_RESULTS, DISPLAY_ONLY, NO_OASCORE ->
                Component.translatable(line.status().translationKey());
        };
        Font font = Minecraft.getInstance().font;
        String text = full.getString();
        String first = font.getSplitter().splitLines(text, line.width(), Style.EMPTY).stream()
            .findFirst().map(FormattedText::getString).orElse("");
        String rest = text.substring(first.length()).strip();
        return new Wrapped(text, first, ShortText.of(font, rest, line.width()));
    }

    private record Wrapped(String full, String first, ShortText second) {
    }

    private record Shown(StatusLine status, Optional<Component> refusal, int width) {
    }
}
