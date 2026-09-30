package oas.dreyka.oascore.config.storage;

import java.nio.file.Path;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;

public record ConfigHome(Path oasRoot, boolean client) {
    public static ConfigHome fromLoader(String modId) {
        try {
            FabricLoader loader = FabricLoader.getInstance();
            return new ConfigHome(loader.getConfigDir().resolve("oas"), loader.getEnvironmentType() == EnvType.CLIENT);
        } catch (RuntimeException e) {
            throw new IllegalStateException(modId + " needs a launched game to register, declaring and reading settings do not", e);
        }
    }
}
