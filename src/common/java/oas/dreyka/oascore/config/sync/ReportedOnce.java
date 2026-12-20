package oas.dreyka.oascore.config.sync;

import java.util.LinkedHashSet;
import java.util.Set;

final class ReportedOnce {
    static final int MOST_KEPT = 64;
    private final Set<String> keys = new LinkedHashSet<>();

    synchronized boolean firstTime(String key) {
        if (!keys.add(key)) {
            return false;
        }
        if (keys.size() > MOST_KEPT) {
            keys.remove(keys.iterator().next());
        }
        return true;
    }

    synchronized int size() {
        return keys.size();
    }
}
