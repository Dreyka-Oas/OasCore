package oas.dreyka.oascore.client.boot;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;
import oas.dreyka.oascore.boot.report.InstallReport;
import oas.dreyka.oascore.boot.text.BootKeys;
import oas.dreyka.oascore.boot.text.BootText;
import oas.dreyka.oascore.client.view.Canvas;
import oas.dreyka.oascore.client.view.TextButton;
import oas.dreyka.oascore.client.view.ViewScreen;

public final class InstallProblemScreen extends ViewScreen {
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
    protected void build() {
        int rowWidth = Math.min(width - 40, 460);
        intro = font.split(translated(text, BootKeys.INTRO), rowWidth);
        List<ProblemRow> rows = report.problems().stream()
            .map(problem -> new ProblemRow(problem, text, font, rowWidth - ProblemRow.BUTTON_WIDTH - 8, this))
            .toList();
        ProblemList list = addRenderableWidget(new ProblemList(rowWidth, rows));
        list.place(0, LIST_TOP, width, height - LIST_TOP - FOOTER);
        TextButton quit = addRenderableWidget(new TextButton(200, 20, translated(text, BootKeys.QUIT), Minecraft.getInstance()::stop));
        quit.setPosition(width / 2 - 100, height - 30);
    }

    @Override
    protected void draw(Canvas canvas, int mouseX, int mouseY) {
        canvas.text(font, title, (width - font.width(title)) / 2, 14, WHITE);
        int y = 30;
        for (FormattedCharSequence line : intro) {
            canvas.text(font, line, (width - font.width(line)) / 2, y, GRAY);
            y += font.lineHeight + 1;
        }
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
