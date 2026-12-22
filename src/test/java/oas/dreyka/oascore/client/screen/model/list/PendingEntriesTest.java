package oas.dreyka.oascore.client.screen.model.list;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

/** Checks the list shown while edits wait for their answer. */
class PendingEntriesTest {
    private static final List<String> CONFIRMED = List.of("minecraft:zombie");

    @Test
    void withNothingSentTheConfirmedListShows() {
        assertEquals(CONFIRMED, new PendingEntries().shown(CONFIRMED));
    }

    @Test
    void aSecondEditBuildsOnTheFirstBeforeTheServerAnswers() {
        PendingEntries pending = new PendingEntries();
        long first = pending.sent("[\"minecraft:zombie\",\"minecraft:husk\"]");
        pending.sent("[\"minecraft:zombie\",\"minecraft:husk\",\"minecraft:pig\"]");

        pending.answered(first);

        assertEquals(List.of("minecraft:zombie", "minecraft:husk", "minecraft:pig"), pending.shown(CONFIRMED));
    }

    @Test
    void onceEveryEditIsAnsweredTheConfirmedListShowsAgain() {
        PendingEntries pending = new PendingEntries();
        long first = pending.sent("[\"minecraft:zombie\",\"minecraft:husk\"]");
        long second = pending.sent("[\"minecraft:zombie\"]");

        pending.answered(first);
        pending.answered(second);

        assertEquals(CONFIRMED, pending.shown(CONFIRMED));
    }

    @Test
    void anAnswerHeardTwiceLeavesTheLaterEditWaiting() {
        PendingEntries pending = new PendingEntries();
        long first = pending.sent("[\"minecraft:zombie\",\"minecraft:husk\"]");
        pending.sent("[\"minecraft:zombie\",\"minecraft:husk\",\"minecraft:pig\"]");

        pending.answered(first);
        pending.answered(first);

        assertEquals(List.of("minecraft:zombie", "minecraft:husk", "minecraft:pig"), pending.shown(CONFIRMED));
    }
}
