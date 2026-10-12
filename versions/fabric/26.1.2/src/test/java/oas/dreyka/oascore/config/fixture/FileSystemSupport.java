package oas.dreyka.oascore.config.fixture;

import java.io.IOException;
import java.nio.file.FileSystemException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Assumptions;

public final class FileSystemSupport {
    private FileSystemSupport() {
    }

    public static void assumePosix(Path path) {
        Assumptions.assumeTrue(path.getFileSystem().supportedFileAttributeViews().contains("posix"), "no POSIX permissions here");
    }

    public static void linkOrSkip(Path link, Path target) throws IOException {
        try {
            Files.createSymbolicLink(link, target);
        } catch (FileSystemException e) {
            Assumptions.abort("symbolic links cannot be made here: " + e.getMessage());
        }
    }
}
