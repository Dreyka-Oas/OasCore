package oas.dreyka.oascore.client.boot;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import oas.dreyka.oascore.boot.report.InstallProblem;
import oas.dreyka.oascore.boot.text.BootKeys;
import oas.dreyka.oascore.boot.text.BootText;
import oas.dreyka.oascore.boot.text.ProblemText;

public final class ProblemRow extends ContainerObjectSelectionList.Entry<ProblemRow> {
    public static final int MIN_HEIGHT = 30;
    public static final int BUTTON_WIDTH = 90;
    private static final int LINE_HEIGHT = 11;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int GRAY = 0xFFB8B8B8;

    private final Font font;
    private final List<Line> lines = new ArrayList<>();
    private final Button download;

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
        download = Button.builder(InstallProblemScreen.translated(text, BootKeys.DOWNLOAD),
                button -> ConfirmLinkScreen.confirmLinkNow(owner, problem.link()))
            .createNarration(message -> AbstractWidget.wrapDefaultNarrationMessage(
                InstallProblemScreen.translated(text, BootKeys.DOWNLOAD_NARRATION, problem.targetName())))
            .width(BUTTON_WIDTH)
            .build();
    }

    public int rowHeight() {
        return Math.max(MIN_HEIGHT, lines.size() * LINE_HEIGHT + 8);
    }

    @Override
    public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float partialTick) {
        int y = getContentY() + 2;
        for (Line line : lines) {
            graphics.text(font, line.text(), getContentX(), y, line.color());
            y += LINE_HEIGHT;
        }
        download.setX(getContentRight() - BUTTON_WIDTH);
        download.setY(getContentY() + 2);
        download.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public List<? extends GuiEventListener> children() {
        return List.of(download);
    }

    @Override
    public List<? extends NarratableEntry> narratables() {
        return List.of(download);
    }

    private void add(Component component, int width, int color) {
        font.split(component, width).forEach(sequence -> lines.add(new Line(sequence, color)));
    }

    private record Line(FormattedCharSequence text, int color) {
    }
}
