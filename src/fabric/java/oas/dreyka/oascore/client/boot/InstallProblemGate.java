package oas.dreyka.oascore.client.boot;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import oas.dreyka.oascore.boot.InstallCheck;
import oas.dreyka.oascore.boot.LaunchReportLog;
import oas.dreyka.oascore.boot.report.InstallProblem;
import oas.dreyka.oascore.boot.report.InstallReport;
import oas.dreyka.oascore.boot.text.BootKeys;
import oas.dreyka.oascore.boot.text.BootText;
import oas.dreyka.oascore.client.game.GameScreens;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Shows the install problems in place of the title screen and stops a quick play. */
public final class InstallProblemGate {
    private static final Logger LOGGER = LoggerFactory.getLogger("OasCore");
    private static InstallProblemScreen screen;
    private static InstallReport shownReport;

    private InstallProblemGate() {
    }

    public static Screen screenFor(Screen requested) {
        return screenFor(requested, InstallCheck.report());
    }

    public static Screen screenFor(Screen requested, InstallReport report) {
        if (!report.hasProblems() || requested instanceof InstallProblemScreen || requested instanceof ConfirmLinkScreen) {
            return requested;
        }
        if (screen == null && requested == null) {
            return null;
        }
        if (screen == null || shownReport != report) {
            BootText text = BootText.forLanguage(Minecraft.getInstance().getLanguageManager().getSelected());
            screen = new InstallProblemScreen(report, text);
            shownReport = report;
            LOGGER.info("OasCore shows the install problem screen in {}, {} row(s)", text.languageCode(),
                report.problems().size());
            if (LOGGER.isDebugEnabled()) {
                screenLines(report, text).forEach(line -> LOGGER.debug("OasCore screen line: {}", line));
            }
        }
        return screen;
    }

    private static List<String> screenLines(InstallReport report, BootText text) {
        List<String> lines = new ArrayList<>();
        lines.add(text.template(BootKeys.TITLE));
        for (InstallProblem problem : report.problems()) {
            lines.addAll(LaunchReportLog.facts(problem, text));
            lines.addAll(LaunchReportLog.violations(problem, text));
        }
        return lines;
    }

    public static boolean holdsQuickPlay() {
        if (!cancelsQuickPlay(InstallCheck.report(), LOGGER)) {
            return false;
        }
        GameScreens.open(new TitleScreen());
        return true;
    }

    static boolean cancelsQuickPlay(InstallReport report, Logger logger) {
        if (!report.hasProblems()) {
            return false;
        }
        logger.info("OasCore cancels quick play, the install has problems");
        LaunchReportLog.problemLines(report, BootText.english()).forEach(logger::error);
        return true;
    }
}
