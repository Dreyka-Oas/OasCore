package oas.dreyka.oascore.gametest.world;

import java.util.concurrent.Phaser;
import java.util.concurrent.atomic.AtomicBoolean;
import net.fabricmc.fabric.impl.client.gametest.threading.ThreadingImpl;

public final class LeaveRace {
    private static final AtomicBoolean ARMED = new AtomicBoolean();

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
        while (phaser.getArrivedParties() < phaser.getRegisteredParties() - 1) {
            Thread.onSpinWait();
        }
    }
}
