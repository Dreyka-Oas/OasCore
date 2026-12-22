package oas.dreyka.oascore.api.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import oas.dreyka.oascore.api.option.Option.Parsed;

/** Checks shared by the tests of refused values. */
final class ParsedChecks {
    private ParsedChecks() {
    }

    static void assertRefused(Refusal expected, Parsed<?> parsed) {
        assertFalse(parsed.isAccepted(), () -> String.valueOf(parsed.value()));
        assertEquals(expected, parsed.refusal());
    }
}
