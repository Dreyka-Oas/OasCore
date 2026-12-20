package oas.dreyka.oascore.platform;

import java.io.InputStream;
import java.nio.file.Path;
import java.util.Optional;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforgespi.language.IModInfo;

/** What OasCore asks the loader. Every loader has its own class of this name. */
public final class Platform {
    private Platform() {
    }

    public static Path configDirectory() {
        return FMLPaths.CONFIGDIR.get();
    }

    public static boolean isClient() {
        return LoaderCalls.isClient();
    }

    public static String modName(String modId) {
        return mod(modId).map(IModInfo::getDisplayName).orElse(modId);
    }

    public static Optional<InputStream> openFile(String modId, String path) {
        return Optional.ofNullable(ModList.get().getModFileById(modId)).flatMap(file -> LoaderCalls.open(file.getFile(), path));
    }

    public static Optional<InputStream> openIcon(String modId) {
        return mod(modId).flatMap(IModInfo::getLogoFile).flatMap(path -> openFile(modId, path));
    }

    private static Optional<IModInfo> mod(String modId) {
        return Optional.ofNullable(ModList.get().getModFileById(modId)).flatMap(
            file -> file.getMods().stream().filter(mod -> mod.getModId().equals(modId)).findFirst());
    }
}
