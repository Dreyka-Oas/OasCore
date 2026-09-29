package oas.dreyka.oascore.config.storage;

import java.nio.file.Path;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;

public record ConfigHome(Path oasRoot, boolean client) {
    private static final String NO_GAME = "OasConfig.register needs a launched game, declaring and reading settings does not";

    public static ConfigHome fromLoader() {
        try {
            FabricLoader loader = FabricLoader.getInstance();
            return new ConfigHome(loader.getConfigDir().resolve("oas"), loader.getEnvironmentType() == EnvType.CLIENT);
        } catch (RuntimeException e) {
            throw new IllegalStateException(NO_GAME, e);
        }
    }
}
