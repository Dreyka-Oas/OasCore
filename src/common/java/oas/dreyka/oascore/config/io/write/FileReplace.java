package oas.dreyka.oascore.config.io.write;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Puts a new file in place of the old one, and tries again when another program holds it. */
final class FileReplace {
    private static final Logger LOGGER = LoggerFactory.getLogger("OasCore");
    private static final long[] PAUSES_MILLIS = {10, 20, 40, 80, 160};

    interface Move {
        void to(Path source, Path target, CopyOption... options) throws IOException;
    }

    interface Pause {
        void sleep(long millis) throws InterruptedException;
    }

    private final Move move;
    private final Pause pause;
    private final AtomicBoolean warned = new AtomicBoolean();

    FileReplace(Move move, Pause pause) {
        this.move = move;
        this.pause = pause;
    }

    static FileReplace onDisk() {
        return new FileReplace(Files::move, Thread::sleep);
    }

    void replace(Path temporary, Path destination) throws IOException {
        AccessDeniedException denied = null;
        for (int attempt = 0; attempt <= PAUSES_MILLIS.length; attempt++) {
            try {
                move.to(temporary, destination, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                return;
            } catch (AtomicMoveNotSupportedException e) {
                move.to(temporary, destination, StandardCopyOption.REPLACE_EXISTING);
                return;
            } catch (AccessDeniedException e) {
                denied = e;
                warnOnce(destination);
                waitBefore(attempt);
            }
        }
        replacePlainly(temporary, destination, denied);
    }

    private void replacePlainly(Path temporary, Path destination, AccessDeniedException denied) throws IOException {
        try {
            move.to(temporary, destination, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            e.addSuppressed(denied);
            throw e;
        }
    }

    private void waitBefore(int attempt) throws InterruptedIOException {
        if (attempt == PAUSES_MILLIS.length) {
            return;
        }
        try {
            pause.sleep(PAUSES_MILLIS[attempt]);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new InterruptedIOException("interrupted while waiting to replace a config file");
        }
    }

    private void warnOnce(Path destination) {
        if (warned.compareAndSet(false, true)) {
            LOGGER.warn("OasCore waits for {}, another program holds it, and tries again", destination.getFileName());
        }
    }
}
