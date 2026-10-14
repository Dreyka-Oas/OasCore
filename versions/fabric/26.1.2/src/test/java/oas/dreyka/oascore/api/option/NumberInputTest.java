package oas.dreyka.oascore.api.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.google.gson.JsonParser;
import java.util.List;
import java.util.Optional;
import oas.dreyka.oascore.api.option.Option.Parsed;
import oas.dreyka.oascore.api.option.Refusal.Reason;
import oas.dreyka.oascore.config.Slot;
import org.junit.jupiter.api.Test;

class NumberInputTest {
    private final DoubleOption decimal = new DoubleOption("wakeChance", 0.25, -100, 100, new Slot<>(0.25));
    private final IntOption whole = new IntOption("sleepDistance", 48, 8, 256, new Slot<>(48));

    @Test
    void aDecimalIsWrittenInPlainDigits() {
        for (String odd : List.of("1d", "1f", "1D", "0x1p3", "0x10", "Infinity", "-Infinity", "1_0", "1e", "+", ".", "1..2")) {
            assertRefused(Refusal.of(Reason.NOT_A_NUMBER), decimal.accept(odd));
        }
        assertEquals(8.0, decimal.accept("8").value());
        assertEquals(-0.5, decimal.accept("-,5").value());
        assertEquals(1.0, decimal.accept("1.").value());
        assertEquals(12.5, decimal.accept("1.25e1").value());
        assertEquals(0.03, decimal.accept(" 3E-2 ").value());
    }

    @Test
    void aWholeNumberWithADecimalPointIsRefusedFromTheFileAsWhenTyped() {
        assertRefused(Refusal.of(Reason.NOT_WHOLE_NUMBER), whole.accept("64.0"));
        assertEquals(Optional.empty(), whole.fromJson(JsonParser.parseString("64.0")));
    }

    @Test
    void aWholeNumberInExponentFormIsRefusedFromTheFileAsWhenTyped() {
        assertRefused(Refusal.of(Reason.NOT_WHOLE_NUMBER), whole.accept("1e2"));
        assertEquals(Optional.empty(), whole.fromJson(JsonParser.parseString("1e2")));
    }

    @Test
    void aPlainWholeNumberPastTheIntRangeStillReadsAsTheNearestInt() {
        assertEquals(Optional.of(64), whole.fromJson(JsonParser.parseString("64")));
        assertEquals(Optional.of(Integer.MAX_VALUE), whole.fromJson(JsonParser.parseString("5000000000")));
        assertEquals(Optional.of(Integer.MIN_VALUE), whole.fromJson(JsonParser.parseString("-5000000000")));
    }

    private static void assertRefused(Refusal expected, Parsed<?> parsed) {
        assertFalse(parsed.isAccepted(), String.valueOf(parsed.value()));
        assertEquals(expected, parsed.refusal());
    }
}
