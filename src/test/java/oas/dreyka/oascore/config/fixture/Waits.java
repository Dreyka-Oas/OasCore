package oas.dreyka.oascore.config.fixture;

import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;

/** Waits for something done by another thread. */
public final class Waits {
    private static final long PAUSE_MILLIS = 20;

    private Waits() {
    }

    /** Checks the condition again and again until it holds or the seconds run out, then says if it holds. */
    public static boolean until(BooleanSupplier condition, int seconds) throws InterruptedException {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(seconds);
        while (!condition.getAsBoolean() && System.nanoTime() < deadline) {
            Thread.sleep(PAUSE_MILLIS);
        }
        return condition.getAsBoolean();
    }
}
