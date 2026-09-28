package oas.dreyka.oascore.client.boot;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import oas.dreyka.oascore.boot.InstallCheck;
import oas.dreyka.oascore.boot.report.InstallReport;
import oas.dreyka.oascore.boot.text.BootText;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class InstallProblemGate {
    private static final Logger LOGGER = LoggerFactory.getLogger("OasCore");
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
            LOGGER.info("OasCore shows the install problem screen, {} row(s)", report.problems().size());
        }
        return screen;
    }

    public static boolean holdsQuickPlay(Minecraft minecraft) {
        if (!InstallCheck.report().hasProblems()) {
            return false;
        }
        LOGGER.info("OasCore cancels quick play, the install has problems");
        minecraft.setScreen(new TitleScreen());
        return true;
    }
}
