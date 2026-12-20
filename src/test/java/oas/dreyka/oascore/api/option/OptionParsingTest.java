package oas.dreyka.oascore.api.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.util.List;
import java.util.Optional;
import oas.dreyka.oascore.api.option.Option.Parsed;
import oas.dreyka.oascore.api.option.Refusal.Reason;
import oas.dreyka.oascore.api.option.list.IdKind;
import oas.dreyka.oascore.api.option.list.ListFlavour;
import oas.dreyka.oascore.config.Slot;
import org.junit.jupiter.api.Test;

class OptionParsingTest {
    @Test
    void wholeNumbersAreReadThenChecked() {
        IntOption option = new IntOption("sleepDistance", 48, 8, 256, new Slot<>(48));
        assertEquals(64, option.accept(" 64 ").value());
        assertRefused(Refusal.of(Reason.NOT_WHOLE_NUMBER), option.accept("12.5"));
        assertRefused(Refusal.of(Reason.NOT_WHOLE_NUMBER), option.accept("far"));
        assertRefused(Refusal.of(Reason.OUT_OF_BOUNDS, "8", "256"), option.accept("999"));
        assertRefused(Refusal.of(Reason.OUT_OF_BOUNDS, "8", "256"), option.accept("99999999999"));
        assertEquals(Optional.of(new Option.Range("8", "256")), option.range());
        assertEquals(Optional.empty(), new IntOption("count", 3, Integer.MIN_VALUE, Integer.MAX_VALUE, new Slot<>(3)).range());
    }

    @Test
    void decimalsTakeAPointOrAComma() {
        DoubleOption option = new DoubleOption("wakeChance", 0.25, 0, 1, new Slot<>(0.25));
        assertEquals(0.5, option.accept("0,5").value());
        assertEquals(0.5, option.accept("0.5").value());
        assertRefused(Refusal.of(Reason.NOT_A_NUMBER), option.accept("NaN"));
        assertRefused(Refusal.of(Reason.NOT_A_NUMBER), option.accept("half"));
        assertRefused(Refusal.of(Reason.OUT_OF_BOUNDS, "0", "1"), option.accept("2"));
        assertEquals("0.25", option.format(0.25));
        assertEquals("1", option.format(1.0));
        assertEquals(0d, option.min());
        assertEquals(1d, option.max());
    }

    @Test
    void booleansAreTrueOrFalse() {
        BoolOption option = new BoolOption("enabled", true, new Slot<>(true));
        assertEquals(false, option.accept("FALSE").value());
        assertRefused(Refusal.of(Reason.NOT_TRUE_OR_FALSE), option.accept("yes"));
    }

    @Test
    void textsStayWithinTheirLength() {
        TextOption option = new TextOption("nameTag", "Sleepy", 16, new Slot<>("Sleepy"));
        assertRefused(Refusal.of(Reason.TOO_LONG, "16"), option.accept("a".repeat(17)));
        assertEquals("a".repeat(16), option.clamp("a".repeat(17)));
    }

    @Test
    void clampNeverSplitsASurrogatePair() {
        String pair = Character.toString(0x1F600);
        TextOption option = new TextOption("nameTag", "x", 5, new Slot<>("x"));
        assertEquals("abcd" + pair, option.clamp("abcd" + pair + "e"));
    }

    @Test
    void choicesAreNamedInLowercase() {
        ChoiceOption<Mode> option = new ChoiceOption<>("sendMode", Mode.GROUPED, new Slot<>(Mode.GROUPED));
        assertEquals(Mode.SINGLE, option.accept("Single").value());
        assertRefused(Refusal.of(Reason.UNKNOWN_CHOICE), option.accept("other"));
        assertEquals(List.of("grouped", "single"), option.names());
        assertEquals("single", option.format(Mode.SINGLE));
    }

    @Test
    void jsonValuesOfTheWrongTypeAreLeftOut() {
        IntOption option = new IntOption("sleepDistance", 48, 8, 256, new Slot<>(48));
        assertEquals(Optional.empty(), option.fromJson(new JsonPrimitive(5.0)));
        assertEquals(Optional.empty(), option.fromJson(new JsonPrimitive(5.5)));
        assertEquals(Optional.empty(), option.fromJson(new JsonPrimitive("5")));
        assertEquals(Optional.of(Integer.MAX_VALUE), option.fromJson(JsonParser.parseString("1000000000000")));
        assertEquals(Optional.empty(), new BoolOption("enabled", true, new Slot<>(true)).fromJson(new JsonPrimitive("yes")));
        assertEquals(Optional.empty(), option.fromJson(JsonParser.parseString("1e10000")));
        DoubleOption doubleOption = new DoubleOption("wakeChance", 0.25, 0, 1, new Slot<>(0.25));
        assertEquals(Optional.empty(), doubleOption.fromJson(JsonParser.parseString("1e400")));
        TextOption textOption = new TextOption("nameTag", "Sleepy", 16, new Slot<>("Sleepy"));
        assertEquals(Optional.empty(), textOption.fromJson(new JsonPrimitive(5)));
        ChoiceOption<Mode> choiceOption = new ChoiceOption<>("sendMode", Mode.GROUPED, new Slot<>(Mode.GROUPED));
        assertEquals(Optional.empty(), choiceOption.fromJson(new JsonPrimitive(true)));
    }

    @Test
    void theValueFollowsTheLocalThenTheServerCopy() {
        Slot<Integer> slot = new Slot<>(48);
        IntOption option = new IntOption("sleepDistance", 48, 8, 256, slot);
        slot.setLocal(64);
        assertEquals(64, option.get());
        slot.setRemote(100);
        assertEquals(100, option.get());
        slot.clearRemote();
        assertEquals(64, option.get());
    }

    @Test
    void refusalsNameTheirTranslationKey() {
        assertEquals("oascore.refusal.out_of_bounds", Refusal.of(Reason.OUT_OF_BOUNDS).translationKey());
    }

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

    private static void assertRefused(Refusal expected, Parsed<?> parsed) {
        assertFalse(parsed.isAccepted());
        assertEquals(expected, parsed.refusal());
    }

    enum Mode {
        GROUPED,
        SINGLE
    }
}
