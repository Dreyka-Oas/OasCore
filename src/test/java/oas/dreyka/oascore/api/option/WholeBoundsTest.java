package oas.dreyka.oascore.api.option;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import oas.dreyka.oascore.config.Slot;
import org.junit.jupiter.api.Test;

/** Checks whole number options with a bound missing. */
class WholeBoundsTest {
    @Test
    void aMissingUpperBoundLeavesTheMaximumOpen() {
        IntOption option = new IntOption("radius", 4, 0, Integer.MAX_VALUE, new Slot<>(4));
        assertEquals(Optional.of(new Option.Range("0", "")), option.range());
    }

    @Test
    void aMissingLowerBoundLeavesTheMinimumOpen() {
        IntOption option = new IntOption("offset", 0, Integer.MIN_VALUE, 10, new Slot<>(0));
        assertEquals(Optional.of(new Option.Range("", "10")), option.range());
    }
}
