package oas.dreyka.oascore.config;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

public final class Slot<T> {
    private final List<Runnable> listeners = new CopyOnWriteArrayList<>();
    private volatile T local;
    private volatile T remote;

    public Slot(T initial) {
        this.local = Objects.requireNonNull(initial);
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
        listeners.forEach(Runnable::run);
    }
}
