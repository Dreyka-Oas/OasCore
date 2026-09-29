package oas.dreyka.oascore.client.sync;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;

public final class TickQueue implements Executor {
    private List<Runnable> pending = new ArrayList<>();

    @Override
    public synchronized void execute(Runnable task) {
        pending.add(task);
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
        ready.forEach(Runnable::run);
    }
}
