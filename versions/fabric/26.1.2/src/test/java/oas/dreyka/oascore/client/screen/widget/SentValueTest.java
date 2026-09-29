package oas.dreyka.oascore.client.screen.widget;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SentValueTest {
    private final SentValue sent = new SentValue();

    @Test
    void theValueInPlaceIsNeverSent() {
        sent.show("48");

        assertFalse(sent.send("48"));
    }

    @Test
    void aTextGoesOnceUntilTheServerAnswers() {
        sent.show("48");

        assertTrue(sent.send("64"));
        assertFalse(sent.send("64"));
    }

    @Test
    void aRefusedTextIsNotSentAgainAtTheNextFocusLoss() {
        sent.show("48");
        assertTrue(sent.send("999"));

        assertFalse(sent.send("999"));
        assertFalse(sent.send("48"));
        assertTrue(sent.send("50"));
    }

    @Test
    void anAcceptedValueBecomesTheReference() {
        sent.show("48");
        sent.send("64");
        sent.show("64");

        assertFalse(sent.send("64"));
        assertTrue(sent.send("48"));
    }
}
