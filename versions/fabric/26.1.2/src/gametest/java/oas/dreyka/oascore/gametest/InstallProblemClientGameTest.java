package oas.dreyka.oascore.gametest;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.VersionParsingException;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import oas.dreyka.oascore.boot.report.InstallProblem;
import oas.dreyka.oascore.boot.report.InstallProblem.Kind;
import oas.dreyka.oascore.boot.report.InstallProblem.Minimum;
import oas.dreyka.oascore.boot.report.InstallReport;
import oas.dreyka.oascore.boot.text.BootText;
import oas.dreyka.oascore.client.boot.InstallProblemScreen;
import oas.dreyka.oascore.client.boot.ProblemList;
import oas.dreyka.oascore.gametest.mixin.ConfirmLinkScreenAccessor;
import oas.dreyka.oascore.gametest.screen.ScreenSteps;
import oas.dreyka.oascore.gametest.screen.TestScreens;
import org.lwjgl.glfw.GLFW;

public final class InstallProblemClientGameTest implements FabricClientGameTest {
    private static final String LINK = "https://modrinth.com/mod/fabric-api";
    private static final int SETTLE_TICKS = 10;

    @Override
    public void runTest(ClientGameTestContext context) {
        context.getInput().resizeWindow(1920, 1080);
        InstallProblemScreen screen = open(context, () -> new InstallProblemScreen(report(), BootText.english()));
        String asked = downloadAsksFor(context, screen);
        open(context, () -> screen);
        context.getInput().pressKey(GLFW.GLFW_KEY_ESCAPE);
        context.waitTicks(SETTLE_TICKS);
        context.takeScreenshot("oascore-install-problem-after-escape");
        boolean kept = context.computeOnClient(client -> client.screen == screen);
        context.setScreen(() -> null);
        ScreenSteps.check(kept && LINK.equals(asked), "Escape to leave the install problem screen open (" + kept
            + ") and Download to ask for " + LINK + " (" + asked + ")");
    }

    private static InstallProblemScreen open(ClientGameTestContext context, Supplier<InstallProblemScreen> screen) {
        context.getInput().setCursorPos(0, 0);
        context.setScreen(screen::get);
        ScreenSteps.await(context, "the install problem screen open", client ->
            client.screen instanceof InstallProblemScreen);
        context.waitTicks(SETTLE_TICKS);
        return context.computeOnClient(client -> (InstallProblemScreen) client.screen);
    }

    private static String downloadAsksFor(ClientGameTestContext context, InstallProblemScreen screen) {
        GuiEventListener download = context.computeOnClient(client -> screen.children().stream()
            .filter(ProblemList.class::isInstance)
            .map(ProblemList.class::cast)
            .findFirst()
            .orElseThrow()
            .children().getFirst().children().getFirst());
        TestScreens.clickAt(context, context.computeOnClient(client -> TestScreens.center(download)));
        ScreenSteps.await(context, "Download to open the link confirmation", client ->
            client.screen instanceof ConfirmLinkScreen);
        return context.computeOnClient(client -> ((ConfirmLinkScreenAccessor) client.screen).oascore$url());
    }

    private static InstallReport report() {
        try {
            return new InstallReport(List.of(new InstallProblem("fabric-api", "Fabric API", Kind.MISSING, Optional.empty(),
                Optional.of(new Minimum(Version.parse("0.155.3"), false)), List.of("OasCore"), List.of(), LINK)));
        } catch (VersionParsingException e) {
            throw new IllegalStateException("the test minimum cannot be parsed", e);
        }
    }
}
