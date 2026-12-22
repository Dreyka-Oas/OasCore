package oas.dreyka.oascore.api.option;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.util.List;
import java.util.Optional;
import oas.dreyka.oascore.api.option.Refusal.Reason;
import oas.dreyka.oascore.config.Slot;
import oas.dreyka.oascore.config.fixture.settings.DemoSettings.Mode;
import oas.dreyka.oascore.config.fixture.TestLetters;
import org.junit.jupiter.api.Test;
import static oas.dreyka.oascore.api.option.ParsedChecks.assertRefused;

/** Checks how each kind of option reads a text or a JSON value. */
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
        String pair = TestLetters.OUTSIDE_THE_BASIC_PLANE;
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
}
