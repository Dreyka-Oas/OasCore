package oas.dreyka.oascore.client.screen;

import static org.junit.jupiter.api.Assertions.assertEquals;

import oas.dreyka.oascore.api.option.Refusal;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class ScreenTextsTest {
    @BeforeAll
    static void bootstrap() {
        EnglishScreen.load();
    }

    @Test
    void theEntriesPanelReadsItsRefusalsAsWholeSentences() {
        assertEquals("This list holds 4 entries at most.",
            ScreenTexts.entryReason(Refusal.of(Refusal.Reason.TOO_MANY, "4")).getString());
    }
}
