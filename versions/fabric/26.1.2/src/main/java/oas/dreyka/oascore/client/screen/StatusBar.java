package oas.dreyka.oascore.client.screen;

import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.model.Remembered;
import oas.dreyka.oascore.client.screen.model.StatusLine;
import oas.dreyka.oascore.client.screen.widget.ShortText;

final class StatusBar {
    private static final int STATUS_COLOR = 0xFFA0A0A0;
    private static final int REFUSAL_COLOR = 0xFFFF5555;
    private static final int MARGIN = 8;

    private final ScreenContent content;
    private final Remembered<Shown, ShortText> text = new Remembered<>(StatusBar::cut);
    private Optional<Component> refusal = Optional.empty();
    private ShortText shown = ShortText.whole("");
    private int shownWidth;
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
        shownWidth = Minecraft.getInstance().font.width(shown.shown());
    }

    void extract(GuiGraphicsExtractor graphics, Font font, int y, int mouseX, int mouseY) {
        graphics.centeredText(font, shown.shown(), width / 2, y, refusal.isPresent() ? REFUSAL_COLOR : STATUS_COLOR);
        if (mouseY >= y - 1 && mouseY < y + font.lineHeight && Math.abs(mouseX - width / 2) <= shownWidth / 2) {
            shown.tooltip(graphics, font, mouseX, mouseY);
        }
    }

    private static ShortText cut(Shown line) {
        Component full = switch (line.status()) {
            case NONE -> Component.empty();
            case REFUSAL -> line.refusal().orElseThrow();
            case LOADING, NO_ANSWER, NO_MODS, NO_RESULTS, DISPLAY_ONLY, NO_OASCORE ->
                Component.translatable(line.status().translationKey());
        };
        return ShortText.of(Minecraft.getInstance().font, full.getString(), line.width());
    }

    private record Shown(StatusLine status, Optional<Component> refusal, int width) {
    }
}
