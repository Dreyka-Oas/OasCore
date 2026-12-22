package oas.dreyka.oascore.config.watch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Checks which files are reported, and that nothing stops the watcher. */
class ConfigWatcherTest {
    @TempDir
    Path folder;

    @Test
    void onlyAJsonFileWrittenInAWatchedFolderIsReported() throws Exception {
        BlockingQueue<Path> changed = new LinkedBlockingQueue<>();
        try (ConfigWatcher watcher = new ConfigWatcher(changed::add)) {
            watcher.watch(folder);
            Files.writeString(folder.resolve("demo.md"), "# Demo");
            Files.writeString(folder.resolve("demo.json.tmp"), "{}");
            Files.writeString(folder.resolve("demo.json"), "{}");
            assertEquals(folder.resolve("demo.json"), changed.poll(5, TimeUnit.SECONDS));
            assertNull(changed.poll(1, TimeUnit.SECONDS));
        }
    }

    @Test
    void watchResumesAfterDirectoryRecreated() throws Exception {
        Path config = folder.resolve("config");
        BlockingQueue<Path> changed = new LinkedBlockingQueue<>();
        try (ConfigWatcher watcher = new ConfigWatcher(changed::add)) {
            watcher.watch(config);
            Files.delete(config);
            recreate(config);
            Files.writeString(config.resolve("demo.json"), "{\"edited\": true}");
            assertEquals(config.resolve("demo.json"), changed.poll(5, TimeUnit.SECONDS));
        }
    }

    @Test
    void aListenersErrorDoesNotStopTheWatcher() throws Exception {
        assertTheWatcherOutlives(new AssertionError("listener boom"));
    }

    @Test
    void aListenerRecursingTooDeepDoesNotStopTheWatcher() throws Exception {
        assertTheWatcherOutlives(new StackOverflowError());
    }

    private void assertTheWatcherOutlives(Error failure) throws Exception {
        AtomicInteger calls = new AtomicInteger();
        BlockingQueue<Path> afterError = new LinkedBlockingQueue<>();
        try (ConfigWatcher watcher = new ConfigWatcher(path -> {
            if (calls.incrementAndGet() == 1) {
                throw failure;
            }
            afterError.add(path);
        })) {
            watcher.watch(folder);
            Files.writeString(folder.resolve("first.json"), "{}");
            Files.writeString(folder.resolve("second.json"), "{}");
            assertEquals(folder.resolve("second.json"), afterError.poll(5, TimeUnit.SECONDS));
        }
    }

    private static void recreate(Path directory) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (true) {
            try {
                Files.createDirectory(directory);
                return;
            } catch (AccessDeniedException deletePending) {
                if (System.nanoTime() > deadline) {
                    throw deletePending;
                }
                Thread.sleep(10);
            }
        }
    }
}
