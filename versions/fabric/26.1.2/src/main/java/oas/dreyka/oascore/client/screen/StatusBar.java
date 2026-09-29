package oas.dreyka.oascore.client.screen;

import java.util.Optional;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

final class StatusBar {
    private static final int STATUS_COLOR = 0xFFA0A0A0;
    private static final int REFUSAL_COLOR = 0xFFFF5555;

    private final ScreenContent content;
    private Optional<Component> refusal = Optional.empty();

    StatusBar(ScreenContent content) {
        this.content = content;
    }

    void show(Component text) {
        refusal = Optional.of(text);
    }

    void clear() {
        refusal = Optional.empty();
    }

    boolean showsRefusal() {
        return refusal.isPresent();
    }

    void extract(GuiGraphicsExtractor graphics, Font font, int width, int y, boolean nothingShown) {
        int color = refusal.isPresent() ? REFUSAL_COLOR : STATUS_COLOR;
        graphics.centeredText(font, content.statusText(refusal, nothingShown), width / 2, y, color);
    }
}
