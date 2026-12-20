package oas.dreyka.oascore.platform;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Optional;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforgespi.locating.IModFile;

/** The calls NeoForge changed in 1.21.9. */
public final class LoaderCalls {
    private LoaderCalls() {
    }

    static boolean isClient() {
        return FMLEnvironment.getDist().isClient();
    }

    static Optional<InputStream> open(IModFile file, String path) {
        try {
            return Optional.ofNullable(file.getContents().openFile(path));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
