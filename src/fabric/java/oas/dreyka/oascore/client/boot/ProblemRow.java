package oas.dreyka.oascore.client.boot;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import oas.dreyka.oascore.boot.report.InstallProblem;
import oas.dreyka.oascore.boot.text.BootKeys;
import oas.dreyka.oascore.boot.text.BootText;
import oas.dreyka.oascore.boot.text.ProblemText;
import oas.dreyka.oascore.client.view.Canvas;
import oas.dreyka.oascore.client.view.Links;
import oas.dreyka.oascore.client.view.ScrollRow;
import oas.dreyka.oascore.client.view.TextButton;

public final class ProblemRow extends ScrollRow {
    public static final int MIN_HEIGHT = 30;
    public static final int BUTTON_WIDTH = 90;
    private static final int LINE_HEIGHT = 11;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int GRAY = 0xFFB8B8B8;

    private final Font font;
    private final List<Line> lines = new ArrayList<>();
    private final TextButton download;

    public ProblemRow(InstallProblem problem, BootText text, Font font, int textWidth, Screen owner) {
        this.font = font;
        ChatFormatting kindColor = problem.kind() == InstallProblem.Kind.DOES_NOT_FIT ? ChatFormatting.GOLD : ChatFormatting.RED;
        Component kind = InstallProblemScreen.translated(text, ProblemText.kindKey(problem.kind())).withStyle(kindColor);
        add(InstallProblemScreen.translated(text, BootKeys.ROW, Component.literal(problem.targetName()), kind), textWidth, WHITE);
        ProblemText.versions(problem).ifPresent(versions ->
            add(InstallProblemScreen.translated(text, versions.key(), versions.args().toArray()), textWidth, GRAY));
        add(InstallProblemScreen.translated(text, BootKeys.NEEDED_BY, ProblemText.requesters(problem)), textWidth, GRAY);
        problem.violations().forEach(violation -> add(InstallProblemScreen.translated(text, BootKeys.VIOLATION,
            violation.requesterName(), violation.constraint()), textWidth, GRAY));
        download = new TextButton(BUTTON_WIDTH, 20, InstallProblemScreen.translated(text, BootKeys.DOWNLOAD),
            () -> Links.ask(owner, problem.link()),
            () -> InstallProblemScreen.translated(text, BootKeys.DOWNLOAD_NARRATION, problem.targetName()));
    }

    @Override
    public int height() {
        return Math.max(MIN_HEIGHT, lines.size() * LINE_HEIGHT + 8);
    }

    @Override
    protected void placed() {
        download.setPosition(right() - BUTTON_WIDTH, top() + 2);
    }

    @Override
    protected void draw(Canvas canvas, int mouseX, int mouseY, boolean hovered) {
        int y = top() + 2;
        for (Line line : lines) {
            canvas.text(font, line.text(), left(), y, line.color());
            y += LINE_HEIGHT;
        }
        canvas.draw(download, mouseX, mouseY);
    }

    @Override
    public List<AbstractWidget> widgets() {
        return List.of(download);
    }

    private void add(Component component, int width, int color) {
        font.split(component, width).forEach(sequence -> lines.add(new Line(sequence, color)));
    }

    private record Line(FormattedCharSequence text, int color) {
    }
}
