package oas.dreyka.oascore.api.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import oas.dreyka.oascore.api.option.Refusal.Reason;
import oas.dreyka.oascore.config.Slot;
import org.junit.jupiter.api.Test;
import static oas.dreyka.oascore.config.fixture.TestLetters.OUTSIDE_THE_BASIC_PLANE;

/** Checks that text limits count whole characters. */
class TextLengthTest {
    @Test
    void aCharacterOutsideTheBasicPlaneCountsOnce() {
        TextOption option = new TextOption("nameTag", "", 4, new Slot<>(""));
        assertTrue(option.accept(OUTSIDE_THE_BASIC_PLANE.repeat(4)).isAccepted());
        assertEquals(Optional.of(Refusal.of(Reason.TOO_LONG, "4")), option.check(OUTSIDE_THE_BASIC_PLANE.repeat(5)));
    }

    @Test
    void clampKeepsAsManyCharactersAsTheMaximum() {
        TextOption option = new TextOption("nameTag", "", 4, new Slot<>(""));
        assertEquals(OUTSIDE_THE_BASIC_PLANE.repeat(4), option.clamp(OUTSIDE_THE_BASIC_PLANE.repeat(6)));
        assertEquals("ab" + OUTSIDE_THE_BASIC_PLANE + "c", option.clamp("ab" + OUTSIDE_THE_BASIC_PLANE + "cd"));
    }

    @Test
    void aDefaultIsMeasuredTheSameWay() {
        String fourCharacters = OUTSIDE_THE_BASIC_PLANE.repeat(4);
        assertEquals(fourCharacters, new TextOption("nameTag", fourCharacters, 4, new Slot<>(fourCharacters)).defaultValue());
    }
}
