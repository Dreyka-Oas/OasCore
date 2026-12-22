package oas.dreyka.oascore.config.storage;

import java.nio.file.Path;
import oas.dreyka.oascore.platform.Platform;

/** Where the settings are kept, and whether this is a client. */
public record ConfigHome(Path oasRoot, boolean client) {
    public static ConfigHome fromLoader(String modId) {
        try {
            return new ConfigHome(Platform.configDirectory().resolve("oas"), Platform.isClient());
        } catch (RuntimeException e) {
            throw new IllegalStateException(modId + " needs a launched game to register, declaring and reading settings do not", e);
        }
    }
}
