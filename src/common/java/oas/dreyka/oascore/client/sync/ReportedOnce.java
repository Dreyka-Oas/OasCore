package oas.dreyka.oascore.client.sync;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class ReportedOnce {
    private static final Set<String> REPORTED = ConcurrentHashMap.newKeySet();

    private ReportedOnce() {
    }

    public static boolean firstTime(String problem) {
        return REPORTED.add(problem);
    }

    static void forget() {
        REPORTED.clear();
    }
}
