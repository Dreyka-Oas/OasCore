package oas.dreyka.oascore.config.watch;

import static java.nio.file.StandardWatchEventKinds.ENTRY_CREATE;
import static java.nio.file.StandardWatchEventKinds.ENTRY_MODIFY;

import java.io.IOException;
import java.nio.file.ClosedWatchServiceException;
import java.nio.file.DirectoryStream;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Watches the settings folders and reports a file once nothing writes to it any more. */
public final class ConfigWatcher implements AutoCloseable {
    private static final Logger LOGGER = LoggerFactory.getLogger("OasCore");
    private static final long QUIET_MILLIS = 250;

    private final WatchService service;
    private final Consumer<Path> onChange;
    private final Map<WatchKey, Path> directories = new ConcurrentHashMap<>();
    private final Set<Path> lost = new HashSet<>();
    private volatile boolean closing;

    public ConfigWatcher(Consumer<Path> onChange) throws IOException {
        this.service = FileSystems.getDefault().newWatchService();
        this.onChange = onChange;
        Thread thread = new Thread(this::run, "OasCore config watcher");
        thread.setDaemon(true);
        thread.start();
    }

    public void watch(Path directory) throws IOException {
        Files.createDirectories(directory);
        register(directory);
    }

    @Override
    public void close() throws IOException {
        closing = true;
        service.close();
    }

    private void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                Set<Path> changed = new LinkedHashSet<>();
                WatchKey first = lost.isEmpty() ? service.take() : poll();
                for (WatchKey next = first; next != null; next = poll()) {
                    collect(next, changed);
                }
                lost.removeIf(directory -> rewatched(directory, changed));
                changed.forEach(this::report);
            }
        } catch (InterruptedException | ClosedWatchServiceException stopped) {
            LOGGER.debug("OasCore config watcher stopped");
        }
    }

    private WatchKey poll() throws InterruptedException {
        return service.poll(QUIET_MILLIS, TimeUnit.MILLISECONDS);
    }

    private void collect(WatchKey key, Set<Path> changed) {
        Path directory = directories.get(key);
        for (WatchEvent<?> event : key.pollEvents()) {
            if (directory != null && event.context() instanceof Path name && name.toString().endsWith(".json")) {
                changed.add(directory.resolve(name));
            }
        }
        if (!key.reset() && directory != null && !closing) {
            directories.remove(key);
            lost.add(directory);
            LOGGER.info("OasCore lost {}, watching resumes when it comes back", directory);
        }
    }

    private boolean rewatched(Path directory, Set<Path> changed) {
        if (!Files.isDirectory(directory)) {
            return false;
        }
        try {
            register(directory);
        } catch (IOException stillDeleting) {
            return false;
        }
        try (DirectoryStream<Path> files = Files.newDirectoryStream(directory, "*.json")) {
            files.forEach(changed::add);
        } catch (IOException e) {
            LOGGER.warn("OasCore could not list {} after it came back", directory, e);
        }
        return true;
    }

    private void register(Path directory) throws IOException {
        directories.put(directory.register(service, ENTRY_CREATE, ENTRY_MODIFY), directory);
    }

    private void report(Path file) {
        ListenerFailure.guarded(() -> onChange.accept(file), e -> LOGGER.error("OasCore could not apply the change made to {}", file, e));
    }
}
