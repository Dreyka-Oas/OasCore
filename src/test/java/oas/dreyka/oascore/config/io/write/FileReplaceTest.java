package oas.dreyka.oascore.config.io.write;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Checks how a file held by another program is replaced. */
class FileReplaceTest {
    private static final String OLD = "{\"serverEnabled\": false}\n";
    private static final String NEW = "{\"serverEnabled\": true}\n";

    @TempDir
    Path folder;

    private final List<Long> pauses = new ArrayList<>();

    @Test
    void aMoveDeniedTwiceIsTriedAgainAfterGrowingPauses() throws IOException {
        Path file = existing();
        DeniedMoves moves = new DeniedMoves(2, false);
        ConfigFileWriter.write(file, NEW, channel -> channel, new FileReplace(moves, pauses::add));
        assertEquals(NEW, Files.readString(file));
        assertEquals(3, moves.atomicCalls);
        assertEquals(2, pauses.size());
        assertTrue(pauses.get(1) > pauses.get(0), () -> "pauses " + pauses);
        assertOnlyTheFileIsLeft(file);
    }

    @Test
    void anAtomicMoveThatKeepsBeingDeniedFallsBackToAPlainReplace() throws IOException {
        Path file = existing();
        DeniedMoves moves = new DeniedMoves(Integer.MAX_VALUE, false);
        ConfigFileWriter.write(file, NEW, channel -> channel, new FileReplace(moves, pauses::add));
        assertEquals(NEW, Files.readString(file));
        assertEquals(1, moves.plainCalls);
        assertOnlyTheFileIsLeft(file);
    }

    @Test
    void aFileThatCannotBeReplacedAtAllKeepsItsOldTextAndNoTemporaryFile() throws IOException {
        Path file = existing();
        DeniedMoves moves = new DeniedMoves(Integer.MAX_VALUE, true);
        FileReplace replace = new FileReplace(moves, pauses::add);
        assertThrows(AccessDeniedException.class, () -> ConfigFileWriter.write(file, NEW, channel -> channel, replace));
        assertEquals(OLD, Files.readString(file));
        assertOnlyTheFileIsLeft(file);
    }

    @Test
    void aFileSystemWithoutAtomicMovesReplacesAtOnce() throws IOException {
        Path file = existing();
        FileReplace replace = new FileReplace((source, target, options) -> {
            if (List.of(options).contains(StandardCopyOption.ATOMIC_MOVE)) {
                throw new AtomicMoveNotSupportedException(source.toString(), target.toString(), "none");
            }
            Files.move(source, target, options);
        }, pauses::add);
        ConfigFileWriter.write(file, NEW, channel -> channel, replace);
        assertEquals(NEW, Files.readString(file));
        assertEquals(List.of(), pauses);
    }

    @Test
    void aReaderHoldingTheFileOnlyDelaysTheWrite() throws Exception {
        Path file = existing();
        FileInputStream reader = new FileInputStream(file.toFile());
        Thread release = new Thread(() -> closeAfter(reader, 60));
        release.start();
        ConfigFileWriter.write(file, NEW);
        release.join();
        assertEquals(NEW, Files.readString(file));
    }

    private Path existing() throws IOException {
        Path file = folder.resolve("demo.json");
        Files.writeString(file, OLD);
        return file;
    }

    private void assertOnlyTheFileIsLeft(Path file) throws IOException {
        try (Stream<Path> files = Files.list(folder)) {
            assertEquals(List.of(file), files.toList());
        }
    }

    private static void closeAfter(FileInputStream reader, long millis) {
        try (reader) {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static final class DeniedMoves implements FileReplace.Move {
        private final int deniedAtomicCalls;
        private final boolean plainDenied;
        private int atomicCalls;
        private int plainCalls;

        private DeniedMoves(int deniedAtomicCalls, boolean plainDenied) {
            this.deniedAtomicCalls = deniedAtomicCalls;
            this.plainDenied = plainDenied;
        }

        @Override
        public void to(Path source, Path target, CopyOption... options) throws IOException {
            boolean atomic = List.of(options).contains(StandardCopyOption.ATOMIC_MOVE);
            int calls = atomic ? ++atomicCalls : ++plainCalls;
            if (atomic ? calls <= deniedAtomicCalls : plainDenied) {
                throw new AccessDeniedException(target.toString());
            }
            Files.move(source, target, options);
        }
    }
}
