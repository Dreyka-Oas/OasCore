package oas.dreyka.oascore.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import oas.dreyka.oascore.gametest.screen.ScreenSteps;
import oas.dreyka.oascore.gametest.world.LeaveRace;
import oas.dreyka.oascore.gametest.world.OpenWorld;
import oas.dreyka.oascore.gametest.world.WorldReady;

public final class WorldLeaveClientGameTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (OpenWorld world = OpenWorld.create(context)) {
            WorldReady.await(world.get());
            LeaveRace.arm();
        }
        ScreenSteps.check(context.computeOnClient(client -> client.level == null && client.getSingleplayerServer() == null),
            "the world left once its server has already drained its tasks for the tick");
    }
}
