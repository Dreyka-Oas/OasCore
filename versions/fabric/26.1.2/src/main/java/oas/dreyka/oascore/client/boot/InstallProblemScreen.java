package oas.dreyka.oascore.client.boot;

import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;
import oas.dreyka.oascore.boot.report.InstallReport;
import oas.dreyka.oascore.boot.text.BootKeys;
import oas.dreyka.oascore.boot.text.BootText;

public final class InstallProblemScreen extends Screen {
    private static final int LIST_TOP = 60;
    private static final int FOOTER = 40;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int GRAY = 0xFFB8B8B8;

    private final InstallReport report;
    private final BootText text;
    private List<FormattedCharSequence> intro = List.of();

    public InstallProblemScreen(InstallReport report, BootText text) {
        super(translated(text, BootKeys.TITLE));
        this.report = report;
        this.text = text;
    }

    static MutableComponent translated(BootText text, String key, Object... args) {
        return Component.translatableWithFallback(key, text.template(key), args);
    }

    @Override
    protected void init() {
        int rowWidth = Math.min(width - 40, 460);
        intro = font.split(translated(text, BootKeys.INTRO), rowWidth);
        List<ProblemRow> rows = report.problems().stream()
            .map(problem -> new ProblemRow(problem, text, font, rowWidth - ProblemRow.BUTTON_WIDTH - 8, this))
            .toList();
        addRenderableWidget(new ProblemList(minecraft, width, height - LIST_TOP - FOOTER, LIST_TOP, rowWidth, rows));
        addRenderableWidget(Button.builder(translated(text, BootKeys.QUIT), button -> minecraft.stop())
            .bounds(width / 2 - 100, height - 30, 200, 20)
            .build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.text(font, title, (width - font.width(title)) / 2, 14, WHITE);
        int y = 30;
        for (FormattedCharSequence line : intro) {
            graphics.text(font, line, (width - font.width(line)) / 2, y, GRAY);
            y += font.lineHeight + 1;
        }
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
