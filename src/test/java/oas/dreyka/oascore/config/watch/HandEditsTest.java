package oas.dreyka.oascore.config.watch;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import oas.dreyka.oascore.api.Side;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Checks which changes count as hand edits and where they are read again. */
class HandEditsTest {
    @TempDir
    Path folder;

    @Test
    void ourOwnWritesAreIgnoredAndOthersAreApplied() throws IOException {
        OwnWrites ownWrites = new OwnWrites();
        HandEdits handEdits = new HandEdits(ownWrites);
        AtomicInteger reloads = new AtomicInteger();
        Path file = folder.resolve("demo.json");
        handEdits.track(file, Side.RULES, reloads::incrementAndGet);
        ownWrites.write(file, "{}\n", () -> Files.writeString(file, "{}\n"));
        handEdits.onChange(file);
        assertEquals(0, reloads.get());
        Files.writeString(file, "{\"general\": {}}\n");
        handEdits.onChange(file);
        assertEquals(1, reloads.get());
        Files.writeString(file, "{}\n");
        handEdits.onChange(file);
        assertEquals(2, reloads.get());
    }

    @Test
    void aChangeSeenWhileOurNextWriteIsUnderwayIsNotAHandEdit() throws Exception {
        OwnWrites ownWrites = new OwnWrites();
        HandEdits handEdits = new HandEdits(ownWrites);
        AtomicInteger reloads = new AtomicInteger();
        Path file = folder.resolve("demo.json");
        handEdits.track(file, Side.RULES, reloads::incrementAndGet);
        ownWrites.write(file, "{}\n", () -> Files.writeString(file, "{}\n"));
        Thread watcher = new Thread(() -> handEdits.onChange(file));
        ownWrites.write(file, "{\"general\": {}}\n", () -> {
            watcher.start();
            while (watcher.isAlive() && watcher.getState() != Thread.State.BLOCKED) {
                Thread.onSpinWait();
            }
            Files.writeString(file, "{\"general\": {}}\n");
        });
        watcher.join();
        assertEquals(0, reloads.get());
    }

    @Test
    void theReloadRunsOnTheExecutorOfItsSide() throws IOException {
        HandEdits handEdits = new HandEdits(new OwnWrites());
        List<Runnable> queued = new ArrayList<>();
        handEdits.useExecutor(Side.DISPLAY, queued::add);
        AtomicInteger reloads = new AtomicInteger();
        Path file = folder.resolve("demo-client.json");
        handEdits.track(file, Side.DISPLAY, reloads::incrementAndGet);
        Files.writeString(file, "{}");
        handEdits.onChange(file);
        assertEquals(0, reloads.get());
        queued.forEach(Runnable::run);
        assertEquals(1, reloads.get());
    }

    @Test
    void aServerRunsReloadsOnItsQueueAndDropsThemOnceStopped() throws IOException {
        AtomicBoolean stopped = new AtomicBoolean();
        List<Runnable> serverQueue = new ArrayList<>();
        Executor standIn = task -> {
            if (stopped.get()) {
                task.run();
            } else {
                serverQueue.add(task);
            }
        };
        HandEdits handEdits = new HandEdits(new OwnWrites());
        handEdits.useExecutor(Side.RULES, new ServerExecutor(standIn, stopped::get));
        AtomicInteger reloads = new AtomicInteger();
        Path file = folder.resolve("demo.json");
        handEdits.track(file, Side.RULES, reloads::incrementAndGet);
        Files.writeString(file, "{}");
        handEdits.onChange(file);
        assertEquals(List.of(0, 1), List.of(reloads.get(), serverQueue.size()));
        serverQueue.remove(0).run();
        assertEquals(1, reloads.get());
        stopped.set(true);
        Files.writeString(file, "{\"general\": {}}");
        assertDoesNotThrow(() -> handEdits.onChange(file));
        assertEquals(1, reloads.get());
    }

    @Test
    void anUntrackedFileIsIgnored() {
        assertDoesNotThrow(() -> new HandEdits(new OwnWrites()).onChange(folder.resolve("other.json")));
    }
}
