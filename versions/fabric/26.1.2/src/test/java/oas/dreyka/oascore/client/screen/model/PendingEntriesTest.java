package oas.dreyka.oascore.client.screen.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class PendingEntriesTest {
    private static final List<String> CONFIRMED = List.of("minecraft:zombie");

    @Test
    void withNothingSentTheConfirmedListShows() {
        assertEquals(CONFIRMED, new PendingEntries().shown(CONFIRMED));
    }

    @Test
    void aSecondEditBuildsOnTheFirstBeforeTheServerAnswers() {
        PendingEntries pending = new PendingEntries();
        pending.sent("[\"minecraft:zombie\",\"minecraft:husk\"]");
        pending.sent("[\"minecraft:zombie\",\"minecraft:husk\",\"minecraft:pig\"]");

        pending.answered();

        assertEquals(List.of("minecraft:zombie", "minecraft:husk", "minecraft:pig"), pending.shown(CONFIRMED));
    }

    @Test
    void onceEveryEditIsAnsweredTheConfirmedListShowsAgain() {
        PendingEntries pending = new PendingEntries();
        pending.sent("[\"minecraft:zombie\",\"minecraft:husk\"]");
        pending.sent("[\"minecraft:zombie\"]");

        pending.answered();
        pending.answered();

        assertEquals(CONFIRMED, pending.shown(CONFIRMED));
    }
}
