package oas.dreyka.oascore.platform;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforgespi.locating.IModFile;

/** The calls NeoForge changed in 1.21.9. */
public final class LoaderCalls {
    private LoaderCalls() {
    }

    static boolean isClient() {
        return FMLEnvironment.dist.isClient();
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
