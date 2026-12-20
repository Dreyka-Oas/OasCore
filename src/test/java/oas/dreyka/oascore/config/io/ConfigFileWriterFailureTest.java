package oas.dreyka.oascore.config.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.WritableByteChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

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
        assertThrows(IOException.class, () -> ConfigFileWriter.write(file, "{\"sleepDistance\": 64}\n", ThenFull::new));
        try (Stream<Path> files = Files.list(folder)) {
            assertEquals(List.of(), files.toList());
        }
    }

    private record ThenFull(WritableByteChannel channel) implements WritableByteChannel {
        @Override
        public int write(ByteBuffer source) throws IOException {
            if (source.position() > 0) {
                throw new IOException("the disk is full");
            }
            int written = channel.write(source.slice(0, 3));
            source.position(written);
            return written;
        }

        @Override
        public boolean isOpen() {
            return channel.isOpen();
        }

        @Override
        public void close() {
        }
    }
}
