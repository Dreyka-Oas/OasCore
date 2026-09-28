package oas.dreyka.oascore.config.watch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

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
}
