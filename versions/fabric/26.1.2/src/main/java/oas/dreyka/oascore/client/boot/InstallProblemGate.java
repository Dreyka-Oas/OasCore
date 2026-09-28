package oas.dreyka.oascore.client.boot;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import oas.dreyka.oascore.boot.InstallCheck;
import oas.dreyka.oascore.boot.report.InstallReport;
import oas.dreyka.oascore.boot.text.BootText;
import org.slf4j.LoggerFactory;

public final class InstallProblemGate {
    private static InstallProblemScreen screen;

    private InstallProblemGate() {
    }

    public static Screen screenFor(Screen requested) {
        InstallReport report = InstallCheck.report();
        if (!report.hasProblems() || requested instanceof InstallProblemScreen || requested instanceof ConfirmLinkScreen) {
            return requested;
        }
        if (screen == null && requested == null) {
            return null;
        }
        if (screen == null) {
            String language = Minecraft.getInstance().getLanguageManager().getSelected();
            screen = new InstallProblemScreen(report, BootText.forLanguage(language));
            LoggerFactory.getLogger("OasCore").info("OasCore shows the install problem screen, {} row(s)", report.problems().size());
        }
        return screen;
    }
}
