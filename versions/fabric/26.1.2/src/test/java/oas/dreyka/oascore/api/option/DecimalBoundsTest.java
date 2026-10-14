package oas.dreyka.oascore.api.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Optional;
import oas.dreyka.oascore.api.option.Option.Parsed;
import oas.dreyka.oascore.api.option.Refusal.Reason;
import oas.dreyka.oascore.config.Slot;
import org.junit.jupiter.api.Test;

class DecimalBoundsTest {
    @Test
    void aMissingUpperBoundIsPositiveInfinity() {
        DoubleOption option = new DoubleOption("radius", 4, 0, Double.POSITIVE_INFINITY, new Slot<>(4.0));
        assertEquals(1e9, option.accept("1000000000").value());
        assertRefused(Refusal.of(Reason.BELOW_MINIMUM, "0"), option.accept("-1"));
        assertEquals(Optional.of(new Option.Range("0", "")), option.range());
        assertEquals(0.0, option.clamp(-5.0));
    }

    @Test
    void aMissingLowerBoundIsNegativeInfinity() {
        DoubleOption option = new DoubleOption("offset", 0, Double.NEGATIVE_INFINITY, 10, new Slot<>(0.0));
        assertEquals(-1e9, option.accept("-1000000000").value());
        assertRefused(Refusal.of(Reason.ABOVE_MAXIMUM, "10"), option.accept("10.5"));
        assertEquals(Optional.of(new Option.Range("", "10")), option.range());
    }

    @Test
    void noBoundOnEitherSideHasNoRange() {
        DoubleOption option = new DoubleOption("shift", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, new Slot<>(0.0));
        assertEquals(Optional.empty(), option.range());
        assertEquals(Optional.empty(), option.check(-1e300));
    }

    @Test
    void aBoundThatIsNotANumberIsStillRefused() {
        assertThrows(IllegalArgumentException.class, () -> new DoubleOption("radius", 4, Double.NaN, 8, new Slot<>(4.0)));
        assertThrows(IllegalArgumentException.class, () -> new DoubleOption("radius", 4, 0, Double.NaN, new Slot<>(4.0)));
    }

    private static void assertRefused(Refusal expected, Parsed<?> parsed) {
        assertFalse(parsed.isAccepted());
        assertEquals(expected, parsed.refusal());
    }
}
