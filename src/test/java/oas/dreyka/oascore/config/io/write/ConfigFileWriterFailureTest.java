package oas.dreyka.oascore.config.io.write;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Checks that a failed write leaves no temporary file. */
class ConfigFileWriterFailureTest {
    @TempDir
    Path folder;

    @Test
    void aFailedMoveDoesNotLeaveATemporaryFile() throws IOException {
        Path file = folder.resolve("demo.json");
        Files.createDirectory(file);
        Files.createFile(file.resolve("child"));
        assertThrows(IOException.class, () -> ConfigFileWriter.write(file, "{}\n"));
        try (Stream<Path> files = Files.list(folder)) {
            assertEquals(List.of(file), files.toList());
        }
    }

    @Test
    void aShortWriteThenAFailureDoesNotLeaveATemporaryFile() throws IOException {
        Path file = folder.resolve("demo.json");
        assertThrows(IOException.class, () -> ConfigFileWriter.write(file, "{\"sleepDistance\": 64}\n", SlowChannel::thenFull));
        try (Stream<Path> files = Files.list(folder)) {
            assertEquals(List.of(), files.toList());
        }
    }
}
