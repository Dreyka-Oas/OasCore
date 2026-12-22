package oas.dreyka.oascore.client.screen.widget;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Checks which texts are sent, and how often. */
class SentValueTest {
    private final SentValue sent = new SentValue();

    @Test
    void theValueInPlaceIsNeverSent() {
        sent.show("48");

        assertFalse(sent.confirm("48"));
        assertFalse(sent.leave("48"));
    }

    @Test
    void aTextGoesOnceUntilTheServerAnswers() {
        sent.show("48");

        assertTrue(sent.confirm("64"));
        assertFalse(sent.confirm("64"));
        assertFalse(sent.leave("64"));
    }

    @Test
    void aRefusedTextIsNotSentAgainAtTheNextFocusLoss() {
        sent.show("48");
        assertTrue(sent.leave("999"));
        sent.refuse("48");

        assertFalse(sent.leave("999"));
        assertFalse(sent.leave("48"));
        assertTrue(sent.leave("50"));
    }

    @Test
    void enterSendsARefusedTextAgainEvenWhenTheServerKeptIt() {
        sent.show("48");
        assertTrue(sent.confirm("100"));
        sent.refuse("100");

        assertFalse(sent.leave("100"));
        assertTrue(sent.confirm("100"));
    }

    @Test
    void anAcceptedValueBecomesTheReference() {
        sent.show("48");
        sent.confirm("64");
        sent.show("64");

        assertFalse(sent.confirm("64"));
        assertTrue(sent.confirm("48"));
    }
}
