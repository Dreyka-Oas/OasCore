package oas.dreyka.oascore.client.sync;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.config.EditOutcome;
import oas.dreyka.oascore.config.sync.payload.EditResultPayload;
import org.junit.jupiter.api.Test;

/** Checks the edits the server never answers. */
class MissingAnswerTest {
    private static final EditOutcome DROPPED = EditOutcome.refused("", Refusal.of(Refusal.Reason.TOO_FAST));

    private final AtomicLong now = new AtomicLong(5_000);
    private final List<EditOutcome> outcomes = new ArrayList<>();
    private final RemoteEditor editor = new RemoteEditor(payload -> {
    }, Runnable::run, now::get);

    @Test
    void anEditTheServerNeverAnswersIsSettledOnce() {
        editor.connect(new Object());
        editor.submit("demo", "sleepDistance", "100", outcomes::add);

        now.addAndGet(RemoteEditor.LONGEST_WAIT_MILLIS - 1);
        editor.settleUnanswered();
        assertTrue(outcomes.isEmpty());

        now.incrementAndGet();
        editor.settleUnanswered();
        editor.settleUnanswered();
        assertEquals(List.of(DROPPED), outcomes);
    }

    @Test
    void theNextEditGetsItsOwnAnswerOnceTheLostOnesAreSettled() {
        editor.connect(new Object());
        editor.submit("demo", "sleepDistance", "100", outcomes::add);
        editor.submit("demo", "sleepDistance", "110", outcomes::add);
        now.addAndGet(RemoteEditor.LONGEST_WAIT_MILLIS);
        editor.submit("demo", "sleepDistance", "120", outcomes::add);
        editor.settleUnanswered();
        editor.complete(EditResultPayload.of("demo", "sleepDistance", EditOutcome.accepted("120")));

        assertEquals(List.of(DROPPED, DROPPED, EditOutcome.accepted("120")), outcomes);
    }
}
