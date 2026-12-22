package oas.dreyka.oascore.client.boot;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import oas.dreyka.oascore.boot.report.InstallProblem;
import oas.dreyka.oascore.boot.text.BootKeys;
import oas.dreyka.oascore.boot.text.BootText;
import oas.dreyka.oascore.boot.text.ProblemText;
import oas.dreyka.oascore.client.screen.ScreenLayout;
import oas.dreyka.oascore.client.view.ButtonPress;
import oas.dreyka.oascore.client.view.Canvas;
import oas.dreyka.oascore.client.view.Links;
import oas.dreyka.oascore.client.view.scroll.ScrollRow;
import oas.dreyka.oascore.client.view.TextButton;

/** One install problem of the screen. */
public final class ProblemRow extends ScrollRow {
    public static final int MIN_HEIGHT = 30;
    public static final int BUTTON_WIDTH = 90;
    private static final int LINE_HEIGHT = 11;
    private static final int TOP_GAP = 2;
    private static final int VERTICAL_ROOM = 8;

    private final Font font;
    private final List<Line> lines = new ArrayList<>();
    private final TextButton download;

    public ProblemRow(InstallProblem problem, BootText text, int textWidth, Screen owner) {
        this.font = Minecraft.getInstance().font;
        ChatFormatting kindColor = problem.kind() == InstallProblem.Kind.DOES_NOT_FIT ? ChatFormatting.GOLD : ChatFormatting.RED;
        Component kind = InstallProblemScreen.translated(text, BootKeys.kind(problem.kind())).withStyle(kindColor);
        add(InstallProblemScreen.translated(text, BootKeys.ROW, Component.literal(problem.targetName()), kind), textWidth, InstallProblemScreen.WHITE);
        ProblemText.versions(problem).ifPresent(versions ->
            add(InstallProblemScreen.translated(text, versions.key(), versions.args().toArray()), textWidth, InstallProblemScreen.GRAY));
        add(InstallProblemScreen.translated(text, BootKeys.NEEDED_BY, ProblemText.requesters(problem)), textWidth, InstallProblemScreen.GRAY);
        problem.violations().forEach(violation -> add(InstallProblemScreen.translated(text, BootKeys.VIOLATION,
            violation.requesterName(), violation.constraint()), textWidth, InstallProblemScreen.GRAY));
        download = new TextButton(BUTTON_WIDTH, ScreenLayout.WIDGET_HEIGHT, InstallProblemScreen.translated(text, BootKeys.DOWNLOAD),
            new ButtonPress(() -> Links.ask(owner, problem.link()),
                () -> InstallProblemScreen.translated(text, BootKeys.DOWNLOAD_NARRATION, problem.targetName())));
    }

    @Override
    public int height() {
        return Math.max(MIN_HEIGHT, lines.size() * LINE_HEIGHT + VERTICAL_ROOM);
    }

    @Override
    protected void placed() {
        download.setPosition(right() - BUTTON_WIDTH, top() + TOP_GAP);
    }

    @Override
    protected void draw(Canvas canvas, int mouseX, int mouseY, boolean hovered) {
        int y = top() + TOP_GAP;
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
