package oas.dreyka.oascore.api.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import java.util.List;
import java.util.Optional;
import oas.dreyka.oascore.api.option.Refusal.Reason;
import oas.dreyka.oascore.api.option.list.IdKind;
import oas.dreyka.oascore.api.option.list.ListFlavour;
import oas.dreyka.oascore.config.Slot;
import org.junit.jupiter.api.Test;
import static oas.dreyka.oascore.api.option.ParsedChecks.assertRefused;

/** Checks how lists are read, checked and written. */
class ListOptionParsingTest {
    @Test
    void eachListFlavourReadsAndWritesAJsonArray() {
        ListOption<String> texts = ListOption.texts("names", List.of("a"), 16, 8, new Slot<>(List.of("a")));
        assertEquals(List.of("Zzz", "b"), texts.accept("[\" Zzz \", \"b\"]").value());
        assertEquals("[\"Zzz\",\"b\"]", texts.format(List.of("Zzz", "b")));
        ListOption<Integer> whole = ListOption.integers("levels", List.of(1), 0, 10, 8, new Slot<>(List.of(1)));
        assertEquals(List.of(3, 1), whole.accept("[3, 1]").value());
        assertEquals("[3,1]", whole.format(List.of(3, 1)));
        ListOption<Double> numbers = ListOption.decimals("chances", List.of(0.5), 0, 1, 8, new Slot<>(List.of(0.5)));
        assertEquals(List.of(0.25, 1.0), numbers.accept("[0.25, 1]").value());
        assertEquals("[0.25,1]", numbers.format(List.of(0.25, 1.0)));
        ListOption<String> ids = ListOption.ids("blocks", IdKind.BLOCK, List.of(), 8, new Slot<>(List.of()));
        assertEquals(List.of("minecraft:stone", "create:gear"), ids.accept("[\"stone\", \"create:gear\"]").value());
        assertEquals("[\"minecraft:stone\"]", ids.format(List.of("minecraft:stone")));
    }

    @Test
    void aListValueIsImmutableWithValueEquality() {
        ListOption<String> texts = ListOption.texts("names", List.of("a"), 16, 8, new Slot<>(List.of("a")));
        List<String> parsed = texts.accept("[\"a\"]").value();
        assertEquals(List.of("a"), parsed);
        assertThrows(UnsupportedOperationException.class, () -> parsed.add("b"));
        assertThrows(UnsupportedOperationException.class, () -> texts.get().add("b"));
    }

    @Test
    void aListThatIsNoJsonArrayIsRefused() {
        ListOption<Integer> whole = ListOption.integers("levels", List.of(), 0, 10, 8, new Slot<>(List.of()));
        assertRefused(Refusal.of(Reason.NOT_A_LIST), whole.accept("3"));
        assertRefused(Refusal.of(Reason.NOT_A_LIST), whole.accept("[1,"));
        assertRefused(Refusal.of(Reason.NOT_A_LIST), whole.accept("[\"x\"]"));
        assertRefused(Refusal.of(Reason.NOT_WHOLE_NUMBER), whole.accept("[1.5]"));
    }

    @Test
    void entriesAreCheckedOneByOne() {
        ListOption<Integer> whole = ListOption.integers("levels", List.of(), 0, 10, 3, new Slot<>(List.of()));
        assertRefused(Refusal.of(Reason.OUT_OF_BOUNDS, "0", "10"), whole.accept("[1, 11]"));
        assertRefused(Refusal.of(Reason.DUPLICATE, "1"), whole.accept("[1, 2, 1]"));
        assertRefused(Refusal.of(Reason.TOO_MANY, "3"), whole.accept("[1, 2, 3, 4]"));
        assertEquals(new Option.Range("0", "10"), whole.entryRange());
        assertEquals(Optional.of(Refusal.of(Reason.OUT_OF_BOUNDS, "0", "10")), whole.checkEntry("12"));
        assertEquals(Optional.of(Refusal.of(Reason.NOT_WHOLE_NUMBER)), whole.checkEntry("x"));
        assertEquals(Optional.empty(), whole.checkEntry("4"));
        ListOption<String> texts = ListOption.texts("names", List.of(), 4, 8, new Slot<>(List.of()));
        assertRefused(Refusal.of(Reason.TOO_LONG, "4"), texts.accept("[\"abcde\"]"));
        assertEquals(new Option.Range("", ""), texts.entryRange());
        assertEquals(4, texts.maxLength());
    }

    @Test
    void idsGetTheMinecraftNamespaceAndAreCheckedForTheirFormOnly() {
        ListOption<String> ids = ListOption.ids("blocks", IdKind.ITEM, List.of(), 8, new Slot<>(List.of()));
        assertEquals("minecraft:stone", ids.normaliseEntry("  stone "));
        assertEquals("create:gear", ids.normaliseEntry("create:gear"));
        assertEquals("minecraft:zombie", ids.normaliseEntry("Zombie"));
        assertEquals(Optional.empty(), ids.checkEntry("mymod:not_registered_yet"));
        assertEquals(Optional.of(Refusal.of(Reason.BAD_ID)), ids.checkEntry("Stone Block"));
        assertRefused(Refusal.of(Reason.BAD_ID), ids.accept("[\"a:b:c\"]"));
        assertRefused(Refusal.of(Reason.DUPLICATE, "minecraft:stone"), ids.accept("[\"stone\", \"minecraft:stone\"]"));
        assertEquals(Optional.of(IdKind.ITEM), ids.idKind());
        assertEquals(ListFlavour.ID, ids.flavour());
        assertEquals(Optional.empty(), ListOption.texts("names", List.of(), 4, 8, new Slot<>(List.of())).idKind());
    }

    @Test
    void idsNeedAKind() {
        assertThrows(NullPointerException.class,
            () -> ListOption.ids("blocks", null, List.of(), 8, new Slot<>(List.of())));
    }

    @Test
    void wholeNumbersPastTheIntRangeAreOutOfBoundsAndOddFormsRefused() {
        ListOption<Integer> whole = ListOption.integers("levels", List.of(), Integer.MIN_VALUE, Integer.MAX_VALUE, 8, new Slot<>(List.of()));
        Refusal outside = Refusal.of(Reason.OUT_OF_BOUNDS, String.valueOf(Integer.MIN_VALUE), String.valueOf(Integer.MAX_VALUE));
        assertRefused(outside, whole.accept("[5000000000]"));
        assertEquals(Optional.of(outside), whole.checkEntry("5000000000"));
        assertEquals(Optional.of(List.of()), whole.fromJson(JsonParser.parseString("[5000000000]")));
        for (String odd : List.of("3f", "0x1p3", "1d", "1.5")) {
            assertEquals(Optional.of(Refusal.of(Reason.NOT_WHOLE_NUMBER)), whole.checkEntry(odd), odd);
        }
        assertRefused(Refusal.of(Reason.NOT_WHOLE_NUMBER), whole.accept("[3.0]"));
    }

    @Test
    void clampDropsBadEntriesDuplicatesAndTheTail() {
        ListOption<Integer> whole = ListOption.integers("levels", List.of(), 0, 10, 3, new Slot<>(List.of()));
        assertEquals(List.of(1, 2, 3), whole.clamp(List.of(1, 99, 2, 1, 3, 4)));
    }

    @Test
    void aListNeverFormatsLongerThanAPacketCarries() {
        ListOption<String> texts = ListOption.texts("names", List.of(), 256, 256, new Slot<>(List.of()));
        List<String> big = java.util.stream.IntStream.range(0, 256).mapToObj(i -> String.format("%0256d", i)).toList();
        assertRefused(Refusal.of(Reason.TOO_LONG, "8192"), texts.accept(texts.format(big)));
        assertTrue(texts.format(texts.clamp(big)).length() <= 8192);
    }
}
