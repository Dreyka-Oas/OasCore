package oas.dreyka.oascore.config.fixture;

import java.io.IOException;
import java.nio.file.FileSystemException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Assumptions;

/** Prepares file trouble for the tests. */
public final class FileSystemSupport {
    private FileSystemSupport() {
    }

    /** A plain file where the backup folder of the demo mod goes, so no backup can be made. */
    public static void blockBackups(Path oasRoot) throws IOException {
        Files.writeString(oasRoot.resolve("demo/backup"), "not a folder");
    }

    public static void linkOrSkip(Path link, Path target) throws IOException {
        try {
            Files.createSymbolicLink(link, target);
        } catch (FileSystemException e) {
            Assumptions.abort("symbolic links cannot be made here: " + e.getMessage());
        }
    }
}
