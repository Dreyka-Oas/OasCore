package oas.dreyka.oascore.client.boot;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;
import oas.dreyka.oascore.boot.report.InstallReport;
import oas.dreyka.oascore.boot.text.BootKeys;
import oas.dreyka.oascore.boot.text.BootText;
import oas.dreyka.oascore.client.screen.ScreenLayout;
import oas.dreyka.oascore.client.view.ButtonPress;
import oas.dreyka.oascore.client.view.Canvas;
import oas.dreyka.oascore.client.view.TextButton;
import oas.dreyka.oascore.client.view.ViewScreen;

/** The screen that lists the install problems, with a download button for each. */
public final class InstallProblemScreen extends ViewScreen {
    private static final int LIST_TOP = 60;
    private static final int FOOTER = 40;
    private static final int SIDES = 40;
    private static final int WIDEST_ROW = 460;
    private static final int BUTTON_GAP = 8;
    private static final int QUIT_FROM_BOTTOM = 30;
    private static final int TITLE_Y = 14;
    private static final int INTRO_Y = 30;
    static final int WHITE = 0xFFFFFFFF;
    static final int GRAY = 0xFFB8B8B8;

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
        int rowWidth = Math.min(width - SIDES, WIDEST_ROW);
        intro = font.split(translated(text, BootKeys.INTRO), rowWidth);
        List<ProblemRow> rows = report.problems().stream()
            .map(problem -> new ProblemRow(problem, text, rowWidth - ProblemRow.BUTTON_WIDTH - BUTTON_GAP, this))
            .toList();
        ProblemList list = addRenderableWidget(new ProblemList(rowWidth, rows));
        list.place(0, LIST_TOP, width, height - LIST_TOP - FOOTER);
        Component quitText = translated(text, BootKeys.QUIT);
        TextButton quit = addRenderableWidget(new TextButton(ScreenLayout.WIDE_WIDGET, ScreenLayout.WIDGET_HEIGHT, quitText,
            ButtonPress.readingItsMessage(quitText, Minecraft.getInstance()::stop)));
        quit.setPosition((width - ScreenLayout.WIDE_WIDGET) / 2, height - QUIT_FROM_BOTTOM);
    }

    @Override
    protected void draw(Canvas canvas, int mouseX, int mouseY) {
        canvas.text(font, title, (width - font.width(title)) / 2, TITLE_Y, WHITE);
        int y = INTRO_Y;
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
