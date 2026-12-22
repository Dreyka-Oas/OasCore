package oas.dreyka.oascore.client.screen;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.config.sync.payload.schema.OptionSchema;
import oas.dreyka.oascore.config.sync.payload.schema.OptionSchema.Kind;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Checks the sentences the screen shows for ranges and refusals. */
class ScreenTextsTest {
    @BeforeAll
    static void bootstrap() {
        EnglishScreen.load();
    }

    @Test
    void theEntriesPanelReadsItsRefusalsAsWholeSentences() {
        assertEquals("This list holds 4 entries at most.",
            ScreenTexts.entryReason(Refusal.of(Refusal.Reason.TOO_MANY, "4")).getString());
    }

    @Test
    void aRangeWithBothBoundsNamesBoth() {
        assertEquals(Optional.of("Between 1 and 5"), range(Kind.INTEGER, "1", "5"));
    }

    @Test
    void aWholeNumberWithOnlyALowerBoundReadsAtLeast() {
        assertEquals(Optional.of("At least 0"), range(Kind.INTEGER, "0", ""));
    }

    @Test
    void aDecimalWithOnlyAnUpperBoundReadsAtMost() {
        assertEquals(Optional.of("At most 2.5"), range(Kind.DECIMAL, "", "2.5"));
    }

    @Test
    void noBoundShowsNoRange() {
        assertEquals(Optional.empty(), range(Kind.DECIMAL, "", ""));
    }

    private static Optional<String> range(Kind kind, String min, String max) {
        OptionSchema option = new OptionSchema("radius", "general", "General", false, kind, "Radius", "", "1", "1",
            min, max, 0, List.of(), List.of());
        return ScreenTexts.range(option).map(Component::getString);
    }
}
