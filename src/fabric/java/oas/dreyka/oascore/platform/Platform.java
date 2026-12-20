package oas.dreyka.oascore.platform;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

/** What OasCore asks the loader. Every loader has its own class of this name. */
public final class Platform {
    private static final int ICON_SIZE = 64;

    private Platform() {
    }

    public static Path configDirectory() {
        return FabricLoader.getInstance().getConfigDir();
    }

    public static boolean isClient() {
        return FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT;
    }

    public static String modName(String modId) {
        return mod(modId).map(mod -> mod.getMetadata().getName()).orElse(modId);
    }

    public static Optional<InputStream> openFile(String modId, String path) {
        return mod(modId).flatMap(mod -> mod.findPath(path)).map(Platform::open);
    }

    public static Optional<InputStream> openIcon(String modId) {
        return mod(modId).flatMap(mod -> mod.getMetadata().getIconPath(ICON_SIZE).flatMap(mod::findPath)).map(Platform::open);
    }

    private static Optional<ModContainer> mod(String modId) {
        return FabricLoader.getInstance().getModContainer(modId);
    }

    private static InputStream open(Path file) {
        try {
            return Files.newInputStream(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
