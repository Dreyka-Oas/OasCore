package oas.dreyka.oascore.gametest.world;

import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/** Waits until the world is drawn. The test API moved this to the connection in 26.2. */
public final class WorldReady {
    private WorldReady() {
    }

    public static void await(TestSingleplayerContext world) {
        world.getClientLevel().waitForChunksRender();
    }
}
