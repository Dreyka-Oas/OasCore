package oas.dreyka.oascore.client.sync;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.config.EditOutcome;
import oas.dreyka.oascore.config.fixture.GameBoot;
import oas.dreyka.oascore.config.sync.payload.EditResultPayload;
import oas.dreyka.oascore.config.sync.payload.EditRulePayload;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Checks that each edit sent to the server gets its own answer. */
class RemoteEditorTest {
    @BeforeAll
    static void bootstrap() {
        GameBoot.start();
    }

    @Test
    void aRemoteEditWaitsForTheServerAnswer() {
        List<EditRulePayload> sent = new ArrayList<>();
        List<EditOutcome> outcomes = new ArrayList<>();
        RemoteEditor editor = new RemoteEditor(sent::add);
        EditOutcome refused = EditOutcome.refused("48", Refusal.of(Refusal.Reason.OUT_OF_BOUNDS, "8", "256"));
        editor.connect(new Object());

        editor.submit("demo", "sleepDistance", "999", outcomes::add);
        assertEquals(List.of(new EditRulePayload("demo", "sleepDistance", "999")), sent);
        assertTrue(outcomes.isEmpty());

        editor.complete(EditResultPayload.of("demo", "sleepDistance", refused));
        editor.complete(EditResultPayload.of("demo", "sleepDistance", refused));
        assertEquals(List.of(refused), outcomes);
    }

    @Test
    void twoEditsOfTheSameSettingEachGetTheirOwnAnswer() {
        List<String> outcomes = new ArrayList<>();
        RemoteEditor editor = new RemoteEditor(payload -> {
        });
        editor.connect(new Object());

        editor.submit("demo", "sleepDistance", "100", outcome -> outcomes.add("first " + outcome.currentText()));
        editor.submit("demo", "sleepDistance", "120", outcome -> outcomes.add("second " + outcome.currentText()));
        editor.complete(EditResultPayload.of("demo", "sleepDistance", EditOutcome.accepted("100")));
        editor.complete(EditResultPayload.of("demo", "sleepDistance", EditOutcome.accepted("120")));

        assertEquals(List.of("first 100", "second 120"), outcomes);
    }

    @Test
    void aSendThatFailsLeavesNothingWaiting() {
        List<EditOutcome> outcomes = new ArrayList<>();
        RemoteEditor editor = new RemoteEditor(payload -> {
            throw new IllegalStateException("not connected");
        });
        editor.connect(new Object());

        assertThrows(IllegalStateException.class, () -> editor.submit("demo", "sleepDistance", "100", outcomes::add));
        editor.complete(EditResultPayload.of("demo", "sleepDistance", EditOutcome.accepted("100")));

        assertTrue(outcomes.isEmpty());
    }

    @Test
    void aThrowingCallbackLeavesTheNextAnswerItsOwnCallback() {
        List<String> outcomes = new ArrayList<>();
        RemoteEditor editor = new RemoteEditor(payload -> {
        });
        editor.connect(new Object());

        editor.submit("demo", "sleepDistance", "100", outcome -> {
            throw new RuntimeException("boom");
        });
        editor.submit("demo", "sleepDistance", "120", outcome -> outcomes.add(outcome.currentText()));
        editor.complete(EditResultPayload.of("demo", "sleepDistance", EditOutcome.accepted("100")));
        editor.complete(EditResultPayload.of("demo", "sleepDistance", EditOutcome.accepted("120")));

        assertEquals(List.of("120"), outcomes);
    }

    @Test
    void aMachineErrorInACallbackStillEndsTheProgram() {
        RemoteEditor editor = new RemoteEditor(payload -> {
        });
        editor.connect(new Object());

        editor.submit("demo", "sleepDistance", "100", outcome -> {
            throw new OutOfMemoryError("test");
        });

        assertThrows(OutOfMemoryError.class,
            () -> editor.complete(EditResultPayload.of("demo", "sleepDistance", EditOutcome.accepted("100"))));
    }
}
