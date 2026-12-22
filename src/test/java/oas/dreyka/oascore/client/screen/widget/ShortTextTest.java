package oas.dreyka.oascore.client.screen.widget;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.function.ToIntFunction;
import org.junit.jupiter.api.Test;

/** Checks how a long text is cut. */
class ShortTextTest {
    private static final ToIntFunction<String> SIX_WIDE = text -> text.length() * 6;

    @Test
    void aTextThatFitsStaysWhole() {
        ShortText text = ShortText.of(SIX_WIDE, "Envoi", "", 60);

        assertEquals("Envoi", text.shown());
        assertFalse(text.isCut());
    }

    @Test
    void aCutTextEndsWithAnEllipsisInsideItsWidth() {
        ShortText text = ShortText.of(SIX_WIDE, "Distance de sommeil", "", 60);

        assertEquals("Distanc...", text.shown());
        assertTrue(text.isCut());
    }

    @Test
    void theCountStaysVisibleWhenTheNameIsCut() {
        ShortText text = ShortText.of(SIX_WIDE, "OasCore Demo", " (2)", 60);

        assertEquals("Oas... (2)", text.shown());
        assertTrue(SIX_WIDE.applyAsInt(text.shown()) <= 60);
    }
}
