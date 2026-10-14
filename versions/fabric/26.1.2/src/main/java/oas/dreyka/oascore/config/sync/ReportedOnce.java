package oas.dreyka.oascore.config.sync;

import java.util.LinkedHashSet;
import java.util.SequencedSet;

final class ReportedOnce {
    static final int MOST_KEPT = 64;
    private final SequencedSet<String> keys = new LinkedHashSet<>();

    synchronized boolean firstTime(String key) {
        if (!keys.add(key)) {
            return false;
        }
        if (keys.size() > MOST_KEPT) {
            keys.removeFirst();
        }
        return true;
    }

    synchronized int size() {
        return keys.size();
    }
}
