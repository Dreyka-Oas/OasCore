package oas.dreyka.oascore.client.screen.model;

import static oas.dreyka.oascore.client.screen.model.ScreenModelTest.DISPLAY;
import static oas.dreyka.oascore.client.screen.model.ScreenModelTest.RULES;
import static oas.dreyka.oascore.client.screen.model.ScreenModelTest.keys;
import static oas.dreyka.oascore.client.screen.model.ScreenModelTest.mod;
import static oas.dreyka.oascore.client.screen.model.ScreenModelTest.rule;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import oas.dreyka.oascore.config.sync.payload.OptionSchema;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class SearchFilterTest {
    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void aBlankSearchIsEmpty() {
        assertTrue(new SearchFilter("   ").isEmpty());
        assertFalse(new SearchFilter(" dist ").isEmpty());
    }

    @Test
    void theShownNameOrTheKeyMatchesWhateverTheCase() {
        OptionSchema distance = rule("sleepDistance");

        assertTrue(new SearchFilter("DIST").matches(distance, "Distance de sommeil"));
        assertTrue(new SearchFilter("sleepd").matches(distance, "Portée"));
        assertFalse(new SearchFilter("vitesse").matches(distance, "Distance de sommeil"));
    }

    @Test
    void accentsAreIgnoredOnBothSides() {
        OptionSchema chance = rule("wakeChance");

        assertTrue(new SearchFilter("reveil").matches(chance, "Chance de réveil"));
        assertTrue(new SearchFilter("RÉVEIL").matches(chance, "Chance de réveil"));
        assertTrue(new SearchFilter("wâke").matches(chance, "Chance"));
    }

    @Test
    void ligaturesMatchTheirTwoLetters() {
        OptionSchema chance = rule("wakeChance");

        assertTrue(new SearchFilter("coeur").matches(chance, "Cœur"));
        assertTrue(new SearchFilter("OEUF").matches(chance, "Œuf"));
    }

    @Test
    void anEmptyOrBlankSearchMatchesEverything() {
        OptionSchema chance = rule("wakeChance");

        assertTrue(new SearchFilter("").matches(chance, "Chance de réveil"));
        assertTrue(new SearchFilter("   ").matches(chance, "Chance de réveil"));
    }

    @Test
    void resultsKeepOnlyTheModsThatAnswer() {
        ScreenModel model = ScreenModel.local(
            List.of(mod("zeta", "Zeta", rule("speed"), rule("range")), mod("alpha", "Alpha", rule("color"))),
            List.of(), RULES, DISPLAY);

        Map<String, List<OptionSchema>> found = new SearchFilter("ra").apply(model, (modId, option) -> option.key());

        assertEquals(List.of("zeta"), List.copyOf(found.keySet()));
        assertEquals(List.of("range"), keys(found.get("zeta")));
    }
}
