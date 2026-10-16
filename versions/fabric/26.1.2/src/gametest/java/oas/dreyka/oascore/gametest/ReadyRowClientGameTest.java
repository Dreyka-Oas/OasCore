package oas.dreyka.oascore.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import oas.dreyka.oascore.client.screen.ConfigScreen;
import oas.dreyka.oascore.client.screen.OptionList;
import oas.dreyka.oascore.client.screen.model.ScreenModel;
import oas.dreyka.oascore.gametest.demo.DemoOptions;
import oas.dreyka.oascore.gametest.screen.ScreenSteps;
import oas.dreyka.oascore.gametest.screen.TestScreens;

public final class ReadyRowClientGameTest implements FabricClientGameTest {
    private static final String KEY = "enabled";
    private static final int SETTLE_TICKS = 10;

    @Override
    public void runTest(ClientGameTestContext context) {
        context.getInput().resizeWindow(1920, 1080);
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            world.getClientLevel().waitForChunksRender();
            ConfigScreen screen = TestScreens.openSettings(context, DemoOptions.MOD_ID);
            Place before;
            Place after;
            try {
                ScreenSteps.await(context, "the demo settings drawn with the server's rules", client ->
                    screen.model().state() == ScreenModel.State.SERVER);
                context.waitTicks(SETTLE_TICKS);
                before = context.computeOnClient(client -> Place.of(ScreenSteps.list(screen)));
                ScreenSteps.readyRow(context, screen, KEY);
                after = context.computeOnClient(client -> Place.of(ScreenSteps.list(screen)));
            } finally {
                context.setScreen(() -> null);
            }
            ScreenSteps.check(before.whole() && after.equals(before),
                KEY + ", already in view, to leave the list where it was (" + before + " then " + after + ")");
        }
    }

    private record Place(double scroll, boolean whole) {
        static Place of(OptionList list) {
            return new Place(list.scrollAmount(), list.row(DemoOptions.MOD_ID, KEY).filter(list::showsWhole).isPresent());
        }
    }
}
