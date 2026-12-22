package oas.dreyka.oascore.client.sync;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import oas.dreyka.oascore.config.EditOutcome;
import oas.dreyka.oascore.config.sync.payload.EditResultPayload;
import oas.dreyka.oascore.config.sync.payload.EditRulePayload;
import org.junit.jupiter.api.Test;

/** Checks the waiting edits when a connection starts or ends. */
class RemoteEditorConnectionTest {
    private static final EditResultPayload ACCEPTED =
        EditResultPayload.of("demo", "sleepDistance", EditOutcome.accepted("100"));

    private final List<EditOutcome> outcomes = new ArrayList<>();
    private final List<EditRulePayload> sent = new ArrayList<>();
    private final RemoteEditor editor = new RemoteEditor(sent::add);

    @Test
    void submitWithoutConnectionIsRefused() {
        assertThrows(IllegalStateException.class,
            () -> editor.submit("demo", "sleepDistance", "100", outcomes::add));
        editor.connect(new Object());
        editor.complete(ACCEPTED);

        assertTrue(sent.isEmpty());
        assertTrue(outcomes.isEmpty());
    }

    @Test
    void submitAfterTheServerLeftIsRefused() {
        Object connection = new Object();

        editor.connect(connection);
        editor.disconnect(connection);

        assertThrows(IllegalStateException.class,
            () -> editor.submit("demo", "sleepDistance", "100", outcomes::add));
        assertTrue(sent.isEmpty());
    }

    @Test
    void aDisconnectSettlesTheWaitingEditsAsNotSent() {
        Object connection = new Object();

        editor.connect(connection);
        editor.submit("demo", "sleepDistance", "100", outcomes::add);
        editor.disconnect(connection);
        editor.complete(ACCEPTED);

        assertEquals(1, outcomes.size());
        assertFalse(outcomes.get(0).isAccepted());
    }

    @Test
    void theWaitingEditsAreSettledOnTheNextTick() {
        TickQueue ticks = new TickQueue();
        RemoteEditor queued = new RemoteEditor(sent::add, ticks);
        Object connection = new Object();

        queued.connect(connection);
        queued.submit("demo", "sleepDistance", "100", outcomes::add);
        queued.disconnect(connection);
        assertTrue(outcomes.isEmpty());

        ticks.drain();
        assertEquals(1, outcomes.size());
        assertFalse(outcomes.get(0).sent());
    }

    @Test
    void aNewConnectionSettlesTheEditsTheOldOneLeftWaiting() {
        editor.connect(new Object());
        editor.submit("demo", "sleepDistance", "100", outcomes::add);
        editor.connect(new Object());
        editor.complete(ACCEPTED);

        assertEquals(1, outcomes.size());
        assertFalse(outcomes.get(0).isAccepted());
    }

    @Test
    void aLateGoodbyeFromTheOldConnectionLeavesTheNewOnesEditWaiting() {
        Object oldConnection = new Object();
        Object newConnection = new Object();

        editor.connect(oldConnection);
        editor.connect(newConnection);
        editor.submit("demo", "sleepDistance", "100", outcomes::add);
        editor.disconnect(oldConnection);
        editor.complete(ACCEPTED);

        assertEquals(List.of(EditOutcome.accepted("100")), outcomes);
    }
}
