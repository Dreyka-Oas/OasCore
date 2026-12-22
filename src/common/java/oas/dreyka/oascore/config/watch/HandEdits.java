package oas.dreyka.oascore.config.watch;

import java.io.IOException;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import oas.dreyka.oascore.api.Side;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Reads again the files changed by hand, on the thread their side runs on. */
public final class HandEdits implements AutoCloseable {
    private static final Logger LOGGER = LoggerFactory.getLogger("OasCore");

    private final OwnWrites ownWrites;
    private final Map<Path, Tracked> tracked = new ConcurrentHashMap<>();
    private final Map<Side, Executor> executors = new EnumMap<>(Side.class);
    private ConfigWatcher watcher;

    public HandEdits(OwnWrites ownWrites) {
        this.ownWrites = ownWrites;
        executors.put(Side.RULES, Runnable::run);
        executors.put(Side.DISPLAY, Runnable::run);
        executors.put(Side.LOCAL, Runnable::run);
    }

    public void track(Path file, Side side, Runnable reload) {
        tracked.put(file.toAbsolutePath().normalize(), new Tracked(side, reload));
    }

    public synchronized void useExecutor(Side side, Executor executor) {
        executors.put(side, executor);
    }

    public synchronized void watch(Path directory) {
        try {
            if (watcher == null) {
                watcher = new ConfigWatcher(this::onChange);
            }
            watcher.watch(directory);
        } catch (IOException e) {
            LOGGER.warn("OasCore cannot watch {}, hand edits apply at the next start", directory, e);
        }
    }

    public void onChange(Path file) {
        Path key = file.toAbsolutePath().normalize();
        Tracked target = tracked.get(key);
        if (target == null || !ownWrites.takeHandEdit(key)) {
            return;
        }
        executorFor(target.side()).execute(target.reload());
    }

    @Override
    public synchronized void close() throws IOException {
        if (watcher != null) {
            watcher.close();
        }
    }

    private synchronized Executor executorFor(Side side) {
        return executors.get(side);
    }

    private record Tracked(Side side, Runnable reload) {
    }
}
