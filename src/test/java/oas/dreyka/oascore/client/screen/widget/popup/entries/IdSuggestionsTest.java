package oas.dreyka.oascore.client.screen.widget.popup.entries;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;
import oas.dreyka.oascore.api.option.list.IdKind;
import oas.dreyka.oascore.client.screen.IdLookup;
import org.junit.jupiter.api.Test;

/** Checks which ids are suggested while typing. */
class IdSuggestionsTest {
    private static final Set<String> MOBS = Set.of("minecraft:zombie", "minecraft:zombie_villager", "minecraft:skeleton",
        "oasdemo:zomb_thing", "minecraft:husk");
    private static final IdLookup LOOKUP = kind -> kind == IdKind.ENTITY ? MOBS : Set.of();

    @Test
    void suggestionsMatchThePathOrTheWholeIdAndSkipWhatIsTaken() {
        IdSuggestions entities = IdSuggestions.of(LOOKUP, IdKind.ENTITY);

        assertEquals(List.of("minecraft:zombie_villager", "oasdemo:zomb_thing"), entities.matching("zom", List.of("minecraft:zombie")));
        assertEquals(List.of("minecraft:skeleton"), entities.matching("minecraft:s", List.of()));
        assertEquals(List.of("minecraft:husk"), entities.matching(" HU", List.of()));
    }

    @Test
    void nothingIsSuggestedBeforeTyping() {
        assertEquals(List.of(), IdSuggestions.of(LOOKUP, IdKind.ENTITY).matching(" ", List.of()));
    }

    @Test
    void atMostSixAreSuggested() {
        Set<String> many = Set.copyOf(IntStream.range(0, 20).mapToObj(index -> "minecraft:stone_" + index).toList());
        IdSuggestions blocks = IdSuggestions.of(kind -> many, IdKind.BLOCK);

        assertEquals(6, blocks.matching("stone", List.of()).size());
    }

    @Test
    void anIdIsUnknownOnlyWhenTheGameKnowsThatKind() {
        IdSuggestions entities = IdSuggestions.of(LOOKUP, IdKind.ENTITY);

        assertTrue(entities.isUnknown("oasdemo:ghost"));
        assertFalse(entities.isUnknown("minecraft:husk"));
        assertFalse(IdSuggestions.of(LOOKUP, IdKind.BIOME).isUnknown("oasdemo:ghost"));
        assertFalse(IdSuggestions.none().isUnknown("oasdemo:ghost"));
    }
}
