package oas.dreyka.oascore.config.sync.screen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;

/** Checks how often a player may ask for the rules. */
class ScreenRequestsTest {
    private static final UUID ALEX = new UUID(0, 1);
    private static final UUID STEVE = new UUID(0, 2);

    private final AtomicLong now = new AtomicLong(5_000);
    private final ScreenRequests requests = new ScreenRequests(now::get);
    private final List<UUID> answers = new ArrayList<>();
    private final List<Due> due = new ArrayList<>();

    private record Due(Runnable task, long at) {
    }

    @Test
    void openingAndReopeningAtAHumanPaceIsAnsweredAtOnce() {
        for (int open = 1; open <= 10; open++) {
            ask(ALEX);
            assertEquals(open, answers.size());
            pass(ScreenRequests.GAP_MILLIS);
        }
        assertTrue(due.isEmpty());
    }

    @Test
    void aReopenTooSoonIsAnsweredLaterAndOnlyOnce() {
        ask(ALEX);
        ask(ALEX);
        ask(ALEX);
        assertEquals(List.of(ALEX), answers);

        pass(ScreenRequests.GAP_MILLIS - 1);
        assertEquals(List.of(ALEX), answers);
        pass(1);
        assertEquals(List.of(ALEX, ALEX), answers);
    }

    @Test
    void anotherPlayerIsNotHeldBack() {
        ask(ALEX);
        ask(ALEX);
        ask(STEVE);

        assertEquals(List.of(ALEX, STEVE), answers);
    }

    @Test
    void aFloodGetsTwoAnswersASecondAndTheLastRequestIsServed() {
        long seed = System.nanoTime();
        System.out.println("ScreenRequestsTest seed " + seed);
        Random random = new Random(seed);
        long start = now.get();
        for (int request = 0; request < 2_000; request++) {
            ask(ALEX);
            pass(random.nextInt(20));
        }
        long most = (now.get() - start) / ScreenRequests.GAP_MILLIS + 1;
        assertTrue(answers.size() <= most, answers.size() + " answers, at most " + most + ", seed " + seed);

        int before = answers.size();
        ask(ALEX);
        pass(ScreenRequests.GAP_MILLIS);
        assertTrue(answers.size() > before, "seed " + seed);
    }

    @Test
    void playersGoneAreForgotten() {
        for (int player = 0; player < 1_000; player++) {
            ask(new UUID(1, player));
            ask(new UUID(1, player));
        }
        pass(ScreenRequests.GAP_MILLIS);
        pass(ScreenRequests.GAP_MILLIS);
        ask(ALEX);

        assertEquals(1, requests.remembered());
    }

    @Test
    void aStoppedServerLeavesNothingOwed() {
        ask(ALEX);
        ask(ALEX);
        due.clear();
        requests.forget();
        assertEquals(0, requests.remembered());

        ask(ALEX);
        assertEquals(List.of(ALEX, ALEX), answers);
    }

    private void ask(UUID player) {
        requests.request(player, () -> answers.add(player), (task, delay) -> due.add(new Due(task, now.get() + delay)));
    }

    private void pass(long millis) {
        now.addAndGet(millis);
        List<Due> ready = due.stream().filter(task -> task.at() <= now.get()).toList();
        due.removeAll(ready);
        ready.forEach(task -> task.task().run());
    }
}
