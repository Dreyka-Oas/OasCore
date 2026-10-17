package oas.dreyka.oascore.gametest;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.VersionParsingException;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.boot.report.InstallProblem;
import oas.dreyka.oascore.boot.report.InstallProblem.Kind;
import oas.dreyka.oascore.boot.report.InstallProblem.Minimum;
import oas.dreyka.oascore.boot.report.InstallReport;
import oas.dreyka.oascore.boot.text.BootKeys;
import oas.dreyka.oascore.client.boot.InstallProblemGate;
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
        boolean controlClosed = escapeClosesAPlainScreen(context);
        Screen screen = open(context, () -> InstallProblemGate.screenFor(new TitleScreen(), report()));
        String asked = downloadAsksFor(context, screen);
        TestScreens.clickAt(context, context.computeOnClient(client ->
            TestScreens.center(TestScreens.widget(client.screen, CommonComponents.GUI_CANCEL))));
        ScreenSteps.await(context, "Cancel to bring the install problem screen back", client -> client.screen == screen);
        context.getInput().pressKey(GLFW.GLFW_KEY_ESCAPE);
        context.waitTicks(SETTLE_TICKS);
        context.takeScreenshot("oascore-install-problem-after-escape");
        boolean kept = context.computeOnClient(client -> client.screen == screen);
        context.setScreen(() -> null);
        ScreenSteps.check(controlClosed, "Escape to close a plain screen, so the key reaches screens at all");
        ScreenSteps.check(kept && LINK.equals(asked), "Escape to leave the install problem screen open (" + kept
            + ") and Download to ask for " + LINK + " (" + asked + ")");
    }

    private static boolean escapeClosesAPlainScreen(ClientGameTestContext context) {
        Screen plain = context.computeOnClient(client -> new Screen(Component.literal("Escape control")) {
        });
        context.getInput().setCursorPos(0, 0);
        context.setScreen(() -> plain);
        ScreenSteps.await(context, "the plain screen open", client -> client.screen == plain);
        context.waitTicks(SETTLE_TICKS);
        context.getInput().pressKey(GLFW.GLFW_KEY_ESCAPE);
        context.waitTicks(SETTLE_TICKS);
        return context.computeOnClient(client -> client.screen != plain);
    }

    private static Screen open(ClientGameTestContext context, Supplier<Screen> screen) {
        context.getInput().setCursorPos(0, 0);
        context.setScreen(screen::get);
        ScreenSteps.await(context, "the install problem screen open", client ->
            client.screen instanceof InstallProblemScreen);
        context.waitTicks(SETTLE_TICKS);
        return context.computeOnClient(client -> client.screen);
    }

    private static String downloadAsksFor(ClientGameTestContext context, Screen screen) {
        String label = context.computeOnClient(client -> Component.translatable(BootKeys.DOWNLOAD).getString());
        AbstractWidget download = context.computeOnClient(client -> screen.children().stream()
            .filter(ProblemList.class::isInstance)
            .map(ProblemList.class::cast)
            .flatMap(list -> list.children().stream())
            .flatMap(row -> row.children().stream())
            .filter(AbstractWidget.class::isInstance)
            .map(AbstractWidget.class::cast)
            .filter(widget -> widget.getMessage().getString().equals(label))
            .findFirst()
            .orElseThrow(() -> new AssertionError("Expected a " + label + " button on the install problem screen")));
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
