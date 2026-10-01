package oas.dreyka.oascore.config;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import oas.dreyka.oascore.config.watch.ListenerFailure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Slot<T> {
    private static final Logger LOGGER = LoggerFactory.getLogger("OasCore");

    private final List<Runnable> listeners = new CopyOnWriteArrayList<>();
    private volatile T local;
    private volatile T remote;
    private volatile String modId = "?";
    private volatile String key = "?";

    public Slot(T initial) {
        this.local = Objects.requireNonNull(initial);
    }

    public void describe(String modId, String key) {
        this.modId = modId;
        this.key = key;
    }

    public T current() {
        T fromServer = remote;
        return fromServer != null ? fromServer : local;
    }

    public T local() {
        return local;
    }

    public void setLocal(T value) {
        local = Objects.requireNonNull(value);
    }

    public void setRemote(T value) {
        remote = Objects.requireNonNull(value);
    }

    public void clearRemote() {
        remote = null;
    }

    public void listen(Runnable listener) {
        listeners.add(listener);
    }

    public void notifyListeners() {
        for (Runnable listener : listeners) {
            try {
                listener.run();
            } catch (Throwable e) {
                if (ListenerFailure.endsTheProgram(e)) {
                    throw e;
                }
                LOGGER.error("OasCore caught a failing listener of {} option {}", modId, key, e);
            }
        }
    }
}
