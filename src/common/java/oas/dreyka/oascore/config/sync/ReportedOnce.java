package oas.dreyka.oascore.config.sync;

import java.util.LinkedHashSet;
import java.util.Set;

/** Keys already reported, the oldest forgotten past a bound so a flood of new keys cannot fill the memory. */
public final class ReportedOnce {
    static final int MOST_KEPT = 64;
    private final Set<String> keys = new LinkedHashSet<>();

    public synchronized boolean firstTime(String key) {
        if (!keys.add(key)) {
            return false;
        }
        if (keys.size() > MOST_KEPT) {
            keys.remove(keys.iterator().next());
        }
        return true;
    }

    public synchronized void forget() {
        keys.clear();
    }

    synchronized int size() {
        return keys.size();
    }
}
