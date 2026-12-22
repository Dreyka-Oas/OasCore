package oas.dreyka.oascore.gametest.world;

import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.io.ConfigPaths;
import oas.dreyka.oascore.demo.DemoOptions;

/** Finds the settings files of the demo mod. */
public final class DemoFiles {
    private DemoFiles() {
    }

    public static Path file(Side side) {
        return ConfigPaths.of(FabricLoader.getInstance().getConfigDir().resolve("oas"), DemoOptions.MOD_ID).file(side);
    }
}
