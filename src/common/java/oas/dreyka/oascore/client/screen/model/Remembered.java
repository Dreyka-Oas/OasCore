package oas.dreyka.oascore.client.screen.model;

import java.util.function.Function;

/** Keeps the last value built until what it was built from changes. */
public final class Remembered<K, V> {
    private final Function<K, V> build;
    private K key;
    private V value;

    public Remembered(Function<K, V> build) {
        this.build = build;
    }

    public V get(K key) {
        if (value == null || !key.equals(this.key)) {
            this.key = key;
            value = build.apply(key);
        }
        return value;
    }
}
