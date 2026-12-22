package oas.dreyka.oascore.gametest.world;

import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.demo.DemoOptions;

/** Changes the rules of the demo mod. */
public final class DemoRules {
    private DemoRules() {
    }

    /** Edits a rule of the demo mod on the server of the world, as an operator would. */
    public static void edit(TestSingleplayerContext world, String key, String text) {
        world.getServer().runOnServer(server -> ConfigRegistry.global().edit(DemoOptions.MOD_ID, key, text, Side.RULES));
    }
}
