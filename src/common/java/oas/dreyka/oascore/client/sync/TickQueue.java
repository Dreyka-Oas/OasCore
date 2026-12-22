package oas.dreyka.oascore.client.sync;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import oas.dreyka.oascore.config.watch.ListenerFailure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Runs the tasks of other threads on the next client tick. */
public final class TickQueue implements Executor {
    private static final Logger LOGGER = LoggerFactory.getLogger("OasCore");

    private List<Runnable> pending = new ArrayList<>();

    @Override
    public synchronized void execute(Runnable task) {
        pending.add(task);
    }

    public synchronized boolean hasPending() {
        return !pending.isEmpty();
    }

    public void drain() {
        List<Runnable> ready;
        synchronized (this) {
            if (pending.isEmpty()) {
                return;
            }
            ready = pending;
            pending = new ArrayList<>();
        }
        ready.forEach(TickQueue::run);
    }

    private static void run(Runnable task) {
        ListenerFailure.guarded(task, e -> LOGGER.error("OasCore caught a failing client tick task {}", task, e));
    }
}
