package oas.dreyka.oascore.gametest.world;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.server.MinecraftServer;
import oas.dreyka.oascore.gametest.screen.ScreenSteps;

/** A test world that is left properly at the end of a test. */
public final class OpenWorld implements AutoCloseable {
    private final ClientGameTestContext context;
    private final TestSingleplayerContext world;

    private OpenWorld(ClientGameTestContext context, TestSingleplayerContext world) {
        this.context = context;
        this.world = world;
    }

    public static OpenWorld create(ClientGameTestContext context) {
        TestSingleplayerContext world = context.worldBuilder().create();
        WorldReady.await(world);
        return new OpenWorld(context, world);
    }

    public TestSingleplayerContext get() {
        return world;
    }

    @Override
    public void close() {
        MinecraftServer server = world.getServer().computeOnServer(running -> running);
        world.getServer().runOnServer(running -> running.halt(false));
        ScreenSteps.await(context, "the world left once its server has stopped", client ->
            client.level == null && client.player == null && server.isShutdown());
        context.setScreen(() -> null);
    }
}
