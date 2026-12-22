package oas.dreyka.oascore.config.watch;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Checks what is remembered after a save that failed. */
class OwnWritesTest {
    @TempDir
    Path folder;

    private final OwnWrites ownWrites = new OwnWrites();

    @Test
    void aSaveThatFailedLeavesTheFormerSaveRecognisedAsOurs() throws IOException {
        Path file = folder.resolve("demo.json");
        ownWrites.write(file, "{\"a\": 1}", () -> Files.writeString(file, "{\"a\": 1}"));

        assertThrows(IOException.class, () -> ownWrites.write(file, "{\"a\": 2}", () -> {
            throw new IOException("disk full");
        }));

        assertFalse(ownWrites.takeHandEdit(file));
    }

    @Test
    void aFirstSaveThatFailedLeavesNoRecordBehind() throws IOException {
        Path file = Files.writeString(folder.resolve("demo.json"), "{\"a\": 2}");

        assertThrows(IOException.class, () -> ownWrites.write(file, "{\"a\": 2}", () -> {
            throw new IOException("disk full");
        }));

        assertTrue(ownWrites.takeHandEdit(file));
    }

    @Test
    void aSaveThatEmptiedTheFileBeforeFailingLeavesItReadAsAHandEdit() throws IOException {
        Path file = folder.resolve("demo.json");
        ownWrites.write(file, "{\"a\": 1}", () -> Files.writeString(file, "{\"a\": 1}"));

        assertThrows(IOException.class, () -> ownWrites.write(file, "{\"a\": 2}", () -> {
            Files.writeString(file, "");
            throw new IOException("disk full");
        }));

        assertTrue(ownWrites.takeHandEdit(file));
    }
}
