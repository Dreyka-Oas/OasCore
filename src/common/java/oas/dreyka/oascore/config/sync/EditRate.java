package oas.dreyka.oascore.config.sync;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.function.LongSupplier;

/** Limits how many edits a player may send in a short time. */
final class EditRate {
    static final int MOST_EDITS = 20;
    static final long WINDOW_MILLIS = 1_000;

    private final LongSupplier millis;
    private final Map<UUID, Stamps> recent = new HashMap<>();

    EditRate(LongSupplier millis) {
        this.millis = millis;
    }

    synchronized boolean allows(UUID player) {
        long now = millis.getAsLong();
        forgetQuiet(now);
        Stamps stamps = recent.computeIfAbsent(player, id -> new Stamps());
        if (now - stamps.oldest() < WINDOW_MILLIS) {
            return false;
        }
        stamps.add(now);
        return true;
    }

    /** Whether a refused edit gets an answer: the first of each window does. */
    synchronized boolean answersRefusal(UUID player) {
        long now = millis.getAsLong();
        Stamps stamps = recent.computeIfAbsent(player, id -> new Stamps());
        if (now - stamps.refusalAnswered < WINDOW_MILLIS) {
            return false;
        }
        stamps.refusalAnswered = now;
        return true;
    }

    private void forgetQuiet(long now) {
        Iterator<Stamps> players = recent.values().iterator();
        while (players.hasNext()) {
            if (now - players.next().newest() >= WINDOW_MILLIS) {
                players.remove();
            }
        }
    }

    private static final class Stamps {
        private final long[] times = new long[MOST_EDITS];
        private int next;
        private long refusalAnswered = Long.MIN_VALUE / 2;

        Stamps() {
            Arrays.fill(times, Long.MIN_VALUE / 2);
        }

        long oldest() {
            return times[next];
        }

        long newest() {
            return Math.max(refusalAnswered, times[(next + MOST_EDITS - 1) % MOST_EDITS]);
        }

        void add(long time) {
            times[next] = time;
            next = (next + 1) % MOST_EDITS;
        }
    }
}
