package oas.dreyka.oascore.api.option.entries;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.util.List;
import java.util.Optional;
import oas.dreyka.oascore.api.option.ListOption;
import oas.dreyka.oascore.api.option.Refusal.Reason;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.config.Slot;
import org.junit.jupiter.api.Test;
import static oas.dreyka.oascore.config.fixture.TestLetters.OUTSIDE_THE_BASIC_PLANE;

/** Checks how single list entries are written and counted. */
class ListEntryFormTest {
    private final ListOption<Double> numbers = ListOption.decimals("chances", List.of(), 0, 1000, 8, new Slot<>(List.of()));
    private final ListOption<Integer> whole = ListOption.integers("levels", List.of(), 0, 100, 8, new Slot<>(List.of()));

    @Test
    void decimalListWritesPlainNumbers() {
        JsonElement written = numbers.toJson(List.of(0.25, 1.0, 100.0, 0.000001));
        assertEquals("[0.25,1,100,0.000001]", written.toString());
        for (JsonElement entry : written.getAsJsonArray()) {
            String type = entry.getAsJsonPrimitive().getAsNumber().getClass().getName();
            assertFalse(type.startsWith("com.google.gson.internal"), type);
        }
        assertEquals(Optional.of(List.of(0.25, 1.0, 100.0, 0.000001)), numbers.fromJson(written));
    }

    @Test
    void aTypedDecimalEntryIsWrittenInPlainDigits() {
        for (String odd : List.of("1d", "1f", "0x1p3", "0x10", "Infinity", "1_0")) {
            assertEquals(Optional.of(Refusal.of(Reason.NOT_A_NUMBER)), numbers.checkEntry(odd), odd);
        }
        assertEquals(Optional.empty(), numbers.checkEntry("0,5"));
        assertEquals(Optional.empty(), numbers.checkEntry(" 3E-2 "));
    }

    @Test
    void aWholeNumberEntryWithADecimalPointIsRefusedFromTheFile() {
        assertEquals(Optional.of(List.of(1)), whole.fromJson(JsonParser.parseString("[1, 3.0, 1e1]")));
        assertFalse(whole.accept("[3.0]").isAccepted());
        assertEquals(Refusal.of(Reason.NOT_WHOLE_NUMBER), whole.accept("[3.0]").refusal());
    }

    @Test
    void aTextEntryCountsACharacterOutsideTheBasicPlaneOnce() {
        ListOption<String> texts = ListOption.texts("names", List.of(), 4, 8, new Slot<>(List.of()));
        String fourCharacters = OUTSIDE_THE_BASIC_PLANE.repeat(4);
        assertEquals(Optional.empty(), texts.checkEntry(fourCharacters));
        assertEquals(Optional.empty(), texts.check(List.of(fourCharacters)));
        assertEquals(Optional.of(Refusal.of(Reason.TOO_LONG, "4")), texts.checkEntry(OUTSIDE_THE_BASIC_PLANE.repeat(5)));
    }
}
