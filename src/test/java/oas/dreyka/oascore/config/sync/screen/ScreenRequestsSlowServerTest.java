package oas.dreyka.oascore.config.sync.screen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/** Checks the answers of a server too slow to run its tasks on time. */
class ScreenRequestsSlowServerTest extends ScreenRequestsRig {
    @Test
    void onASlowServerTheLateAnswerIsNotSentOnTopOfANewOne() {
        ask(ALEX);
        ask(ALEX);
        lag(ScreenRequests.GAP_MILLIS + 100);
        ask(ALEX);
        assertEquals(2, answers.size());

        pass(1);
        assertEquals(2, answers.size());
    }

    @Test
    void aLateAnswerDoesNotServeTheNextRequestTooSoon() {
        ask(ALEX);
        ask(ALEX);
        lag(ScreenRequests.GAP_MILLIS + 100);
        ask(ALEX);
        lag(100);
        ask(ALEX);
        pass(1);
        assertEquals(2, answers.size());

        pass(ScreenRequests.GAP_MILLIS);
        assertEquals(3, answers.size());
    }

    @Test
    void anAnswerOwedBeforeAStopIsNeverSentAfterIt() {
        ask(ALEX);
        ask(ALEX);
        requests.forget();
        ask(ALEX);
        ask(ALEX);
        lag(ScreenRequests.GAP_MILLIS - 1);
        due.remove(0).task().run();

        assertEquals(List.of(ALEX, ALEX), answers);
    }

    @Test
    void aSlowServerNeverAnswersTwiceWithinTheGapAndServesEveryone() {
        long seed = System.nanoTime();
        System.out.println("ScreenRequestsTest slow server seed " + seed);
        Random random = new Random(seed);
        List<UUID> players = List.of(ALEX, STEVE);
        Map<UUID, Long> asked = new HashMap<>();
        Map<UUID, Long> served = new HashMap<>();
        for (int step = 0; step < 20_000; step++) {
            UUID player = players.get(random.nextInt(players.size()));
            if (random.nextInt(3) > 0) {
                asked.put(player, now.get());
                requests.request(player, () -> {
                    Long before = served.put(player, now.get());
                    assertTrue(before == null || now.get() - before >= ScreenRequests.GAP_MILLIS, "seed " + seed);
                }, (task, delay) -> due.add(new Due(task, now.get() + delay)));
            }
            if (random.nextInt(4) == 0) {
                lag(random.nextInt(2_000));
            } else {
                pass(random.nextInt(200));
            }
        }
        lag(ScreenRequests.GAP_MILLIS);
        pass(ScreenRequests.GAP_MILLIS);
        asked.forEach((player, at) -> assertTrue(served.get(player) >= at, "seed " + seed));
        assertTrue(due.isEmpty());
    }
}
