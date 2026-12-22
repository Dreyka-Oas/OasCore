package oas.dreyka.oascore.gametest.world;

import java.time.Duration;
import java.util.concurrent.Phaser;
import java.util.concurrent.atomic.AtomicBoolean;
import net.fabricmc.fabric.impl.client.gametest.threading.ThreadingImpl;

/** Holds the end of the server until the other test threads have arrived, to test leaving a world then. */
public final class LeaveRace {
    private static final AtomicBoolean ARMED = new AtomicBoolean();
    private static final Duration LONGEST_HOLD = Duration.ofSeconds(30);

    private LeaveRace() {
    }

    public static void arm() {
        ARMED.set(true);
    }

    public static void holdHalt() {
        if (!ARMED.getAndSet(false)) {
            return;
        }
        Phaser phaser = ThreadingImpl.PHASER;
        long deadline = System.nanoTime() + LONGEST_HOLD.toNanos();
        while (phaser.getArrivedParties() < phaser.getRegisteredParties() - 1) {
            if (System.nanoTime() - deadline > 0) {
                throw new IllegalStateException("the other test threads did not reach the halt within " + LONGEST_HOLD);
            }
            Thread.onSpinWait();
        }
    }
}
