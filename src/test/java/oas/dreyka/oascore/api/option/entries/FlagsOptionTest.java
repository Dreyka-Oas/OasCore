package oas.dreyka.oascore.api.option.entries;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import oas.dreyka.oascore.api.option.FlagsOption;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.config.Slot;
import oas.dreyka.oascore.config.fixture.settings.FlagSettings;
import oas.dreyka.oascore.config.fixture.settings.FlagSettings.Way;
import org.junit.jupiter.api.Test;

/** Checks how an option made of lines of flags is read, edited and written. */
class FlagsOptionTest {
    private final FlagsOption<Way> rules = FlagSettings.standalone().rules;

    @Test
    void theFileReadsNamesAllAndAllButOne() {
        assertEquals(Map.of("minecraft:zombie", Set.of(Way.NATURAL, Way.EGG), "everything", Set.of(Way.values()),
                "preset:monsters", Set.of(Way.NATURAL, Way.EGG), "minecraft:allay", Set.of()),
            read("{\"zombie\":[\"egg\",\"natural\"],\"everything\":[\"all\"],\"preset:monsters\":[\"!spawner\"],\"minecraft:allay\":[]}"));
    }

    @Test
    void aLineWithAnUnknownFlagIsLeftOutWhole() {
        assertEquals(Map.of("minecraft:zombie", Set.of(Way.EGG)),
            read("{\"zombie\":[\"egg\"],\"creeper\":[\"egg\",\"nature\"],\"cow\":\"egg\",\"pig\":[[]],\"Not an id\":[\"egg\"]}"));
    }

    @Test
    void aValueIsWrittenInTheOrderOfTheFlagsAndReadBack() {
        Map<String, Set<Way>> value = read("{\"zombie\":[\"egg\",\"natural\"],\"everything\":[\"egg\",\"natural\",\"spawner\"]}");

        assertEquals("{\"everything\":[\"all\"],\"minecraft:zombie\":[\"natural\",\"egg\"]}", rules.format(value));
        assertEquals(value, rules.parse(rules.format(value)).value());
    }

    @Test
    void oneLineIsEditedWithoutTouchingTheOthers() {
        Map<String, Set<Way>> before = read("{\"everything\":[\"egg\"]}");

        Map<String, Set<Way>> own = rules.acceptPart(before, "minecraft:zombie", "natural,egg").value();
        Map<String, Set<Way>> exception = rules.acceptPart(own, "minecraft:zombie", FlagsOption.NONE).value();
        Map<String, Set<Way>> gone = rules.acceptPart(exception, "minecraft:zombie", FlagsOption.INHERITED).value();

        assertEquals("natural,egg", rules.formatPart(own, "minecraft:zombie"));
        assertEquals(FlagsOption.NONE, rules.formatPart(exception, "minecraft:zombie"));
        assertEquals(FlagsOption.INHERITED, rules.formatPart(gone, "minecraft:zombie"));
        assertEquals(before, gone);
    }

    @Test
    void anUnknownLineOrFlagIsRefused() {
        assertEquals(Refusal.Reason.UNKNOWN_OPTION, rules.acceptPart(Map.of(), "minecraft:nothing", "egg").refusal().reason());
        assertEquals(Refusal.Reason.UNKNOWN_CHOICE, rules.acceptPart(Map.of(), "minecraft:zombie", "").refusal().reason());
        assertEquals(Refusal.Reason.UNKNOWN_CHOICE, rules.acceptPart(Map.of(), "minecraft:zombie", "egg,nature").refusal().reason());
        assertEquals(Refusal.Reason.UNKNOWN_CHOICE, rules.accept("{\"zombie\":[\"nature\"]}").refusal().reason());
        assertEquals(Refusal.Reason.UNKNOWN_CHOICE, rules.accept("[]").refusal().reason());
        assertEquals(Refusal.Reason.UNKNOWN_CHOICE, rules.accept("{").refusal().reason());
    }

    @Test
    void aValueThatWouldNotFitInAPacketIsRefusedOrCut() {
        Map<String, Set<Way>> huge = new TreeMap<>();
        for (int index = 0; index < 2_000; index++) {
            huge.put("somemod:creature_number_" + index, Set.of(Way.EGG));
        }

        assertEquals(Refusal.Reason.TOO_LONG, rules.check(huge).orElseThrow().reason());
        Map<String, Set<Way>> cut = rules.clamp(huge);
        assertTrue(rules.check(cut).isEmpty());
        assertFalse(cut.isEmpty());
    }

    @Test
    void aFlagCannotTakeAWordTheFileAlreadyUses() {
        assertThrows(IllegalArgumentException.class,
            () -> new FlagsOption<>("rules", Taken.class, List.of(), List::of, new Slot<>(Map.of())));
    }

    private Map<String, Set<Way>> read(String json) {
        return rules.fromJson(JsonParser.parseString(json)).orElseThrow();
    }

    private enum Taken {
        ALL
    }
}
