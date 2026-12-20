package oas.dreyka.oascore.platform;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.forgespi.language.IModFileInfo;
import net.minecraftforge.forgespi.locating.IModFile;

/** The calls Forge changed in 26.1. */
public final class LoaderCalls {
    private LoaderCalls() {
    }

    static boolean isClient() {
        return FMLEnvironment.dist.isClient();
    }

    static Optional<IModFileInfo> file(String modId) {
        return Optional.ofNullable(ModList.get().getModFileById(modId));
    }

    public static Optional<? extends ModContainer> container(String modId) {
        return ModList.get().getModContainerById(modId);
    }

    static Optional<InputStream> open(IModFile file, String path) {
        Path found = file.findResource(path.split("/"));
        if (!Files.isRegularFile(found)) {
            return Optional.empty();
        }
        try {
            return Optional.of(Files.newInputStream(found));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
