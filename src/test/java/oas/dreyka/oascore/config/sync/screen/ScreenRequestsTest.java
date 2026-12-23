package oas.dreyka.oascore.config.sync.screen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/** Checks how often a player may ask for the rules. */
class ScreenRequestsTest extends ScreenRequestsRig {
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
}
