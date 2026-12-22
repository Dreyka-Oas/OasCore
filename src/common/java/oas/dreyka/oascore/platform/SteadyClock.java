package oas.dreyka.oascore.platform;

import java.util.concurrent.TimeUnit;

/** Milliseconds that only go forward, for measuring delays: a change of the system time does not touch them. */
public final class SteadyClock {
    private SteadyClock() {
    }

    public static long millis() {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime());
    }
}
