package oas.dreyka.oascore.config.sync.screen;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.LongSupplier;
import java.util.function.ObjLongConsumer;

/** Answers a player's screen requests at most twice a second, those sent too soon share one later answer. */
public final class ScreenRequests {
    static final long GAP_MILLIS = 500;

    private final LongSupplier millis;
    private final Map<UUID, Long> answered = new HashMap<>();
    private final Map<UUID, Object> owed = new HashMap<>();

    public ScreenRequests(LongSupplier millis) {
        this.millis = millis;
    }

    public void request(UUID player, Runnable answer, ObjLongConsumer<Runnable> later) {
        long now = millis.getAsLong();
        answered.values().removeIf(at -> now - at >= GAP_MILLIS);
        Long last = answered.get(player);
        if (last == null) {
            owed.remove(player);
            answered.put(player, now);
            answer.run();
        } else if (!owed.containsKey(player)) {
            Object ticket = new Object();
            owed.put(player, ticket);
            later.accept(() -> {
                if (owed.remove(player, ticket)) {
                    answered.put(player, millis.getAsLong());
                    answer.run();
                }
            }, last + GAP_MILLIS - now);
        }
    }

    public void forget() {
        answered.clear();
        owed.clear();
    }

    int remembered() {
        return answered.size() + owed.size();
    }
}
