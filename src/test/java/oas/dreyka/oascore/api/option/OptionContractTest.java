package oas.dreyka.oascore.api.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import oas.dreyka.oascore.api.option.Option.Parsed;
import oas.dreyka.oascore.config.Slot;
import org.junit.jupiter.api.Test;

/** Checks what the constructors of the options refuse. */
class OptionContractTest {
    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void slotMustMatchDefault() {
        Slot wrongKind = new Slot<>("far");
        assertThrows(IllegalArgumentException.class, () -> new IntOption("sleepDistance", 48, 8, 256, wrongKind));
        assertThrows(NullPointerException.class, () -> new BoolOption("enabled", true, null));
        assertEquals(48, new IntOption("sleepDistance", 48, 8, 256, new Slot<>(64)).defaultValue());
        assertEquals(List.of(), ListOption.texts("names", List.of(), 16, 4, new Slot<>(List.of("a", "b", "c"))).defaultValue());
    }

    @Test
    void refusalCannotBeNull() {
        assertThrows(NullPointerException.class, () -> Parsed.refused(null));
    }
}
