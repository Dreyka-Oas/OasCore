package oas.dreyka.oascore.client.screen.model.list;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import oas.dreyka.oascore.api.option.Option.Parsed;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.api.option.list.IdKind;
import oas.dreyka.oascore.api.option.list.ListFlavour;
import oas.dreyka.oascore.config.sync.payload.schema.OptionSchema;
import org.junit.jupiter.api.Test;

/** Checks how entries are added to a list, removed from it and summed up. */
class ListEditTest {
    private static final List<String> MOBS = List.of("minecraft:zombie", "minecraft:skeleton", "oasdemo:ghost",
        "minecraft:spider", "minecraft:husk");

    @Test
    void theSummaryShowsWhatFitsAndCountsTheRest() {
        assertEquals("zombie, skeleton +3", ListEdit.summary(MOBS, 19, String::length));
        assertEquals("zombie, skeleton, oasdemo:ghost, spider, husk", ListEdit.summary(MOBS, 200, String::length));
    }

    @Test
    void theSummaryKeepsOneNameEvenWhenNothingFits() {
        assertEquals("zombie +4", ListEdit.summary(MOBS, 1, String::length));
        assertEquals("", ListEdit.summary(List.of(), 100, String::length));
    }

    @Test
    void entriesReadNumbersAsTheyAreWritten() {
        assertEquals(List.of("1", "2.5"), ListEdit.entries("[1,2.5]"));
        assertEquals(List.of("a b"), ListEdit.entries("[\"a b\"]"));
        assertEquals(List.of(), ListEdit.entries("not a list"));
    }

    @Test
    void anIdWithoutNamespaceGetsMinecraft() {
        ListEdit edit = edit(ids(8));

        assertEquals(Parsed.accepted("[\"minecraft:skeleton\",\"minecraft:zombie\"]"),
            edit.add(List.of("minecraft:skeleton"), "  zombie "));
    }

    @Test
    void typedNumbersAreWrittenTheWayTheFileKeepsThem() {
        assertEquals(Parsed.accepted("[3,7]"), edit(integers()).add(List.of("3"), " 007"));
        assertEquals(Parsed.accepted("[1.5]"), edit(decimals()).add(List.of(), "1,50"));
        assertEquals(Parsed.accepted("[\"a b\"]"), edit(texts()).add(List.of(), " a b "));
    }

    @Test
    void refusedEntriesSayWhy() {
        assertEquals(Refusal.Reason.DUPLICATE, edit(ids(8)).add(List.of("minecraft:zombie"), "zombie").refusal().reason());
        assertEquals(Refusal.Reason.BAD_ID, edit(ids(8)).add(List.of(), "Not An Id").refusal().reason());
        assertEquals(Refusal.Reason.TOO_MANY, edit(ids(1)).add(List.of("minecraft:zombie"), "husk").refusal().reason());
        assertEquals(Refusal.Reason.OUT_OF_BOUNDS, edit(integers()).add(List.of(), "11").refusal().reason());
        assertEquals(Refusal.Reason.NOT_WHOLE_NUMBER, edit(integers()).add(List.of(), "1.5").refusal().reason());
        assertEquals(Refusal.Reason.TOO_LONG, edit(texts()).add(List.of(), "seventeen letters").refusal().reason());
    }

    @Test
    void removingKeepsTheOrderOfTheRest() {
        assertEquals("[\"minecraft:zombie\",\"minecraft:husk\"]",
            edit(ids(8)).remove(List.of("minecraft:zombie", "minecraft:spider", "minecraft:husk"), 1));
        assertEquals("[3,9]", edit(integers()).remove(List.of("3", "5", "9"), 1));
    }

    @Test
    void theListIsFullAtItsCap() {
        assertTrue(edit(ids(1)).isFull(List.of("minecraft:zombie")));
        assertFalse(edit(ids(2)).isFull(List.of("minecraft:zombie")));
    }

    @Test
    void aServerCapOutsideOneTo256CannotBeDrawn() {
        assertTrue(ListEdit.of(ids(0)).isEmpty());
        assertTrue(ListEdit.of(ids(257)).isEmpty());
        assertTrue(ListEdit.of(ids(256)).isPresent());
        assertTrue(ListEdit.of(list(ListFlavour.TEXT, Optional.empty(), new Limits("", "", 0, 8))).isEmpty());
        assertTrue(ListEdit.of(list(ListFlavour.INTEGER, Optional.empty(), new Limits("a", "10", 0, 8))).isEmpty());
        assertTrue(ListEdit.of(list(ListFlavour.ID, Optional.empty(), new Limits("", "", 256, 8))).isEmpty());
    }

    private static ListEdit edit(OptionSchema option) {
        return ListEdit.of(option).orElseThrow();
    }

    private static OptionSchema ids(int maxEntries) {
        return list(ListFlavour.ID, Optional.of(IdKind.ENTITY), new Limits("", "", 256, maxEntries));
    }

    private static OptionSchema integers() {
        return list(ListFlavour.INTEGER, Optional.empty(), new Limits("0", "10", 0, 8));
    }

    private static OptionSchema decimals() {
        return list(ListFlavour.DECIMAL, Optional.empty(), new Limits("0", "2", 0, 8));
    }

    private static OptionSchema texts() {
        return list(ListFlavour.TEXT, Optional.empty(), new Limits("", "", 16, 8));
    }

    private static OptionSchema list(ListFlavour flavour, Optional<IdKind> kind, Limits limits) {
        return new OptionSchema("mobs", "general", "General", false, OptionSchema.Kind.LIST, "Mobs", "", "[]", "[]",
            limits.min(), limits.max(), limits.maxLength(), List.of(), List.of(), Optional.of(flavour), kind, limits.maxEntries(),
            Optional.empty());
    }

    private record Limits(String min, String max, int maxLength, int maxEntries) {
    }
}
