package oas.dreyka.oascore.client.screen.row;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.client.screen.EnglishScreen;
import oas.dreyka.oascore.client.screen.OptionList;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Checks the titles of the list: cut, spaced and with their side. */
class HeadingRowTest {
    @BeforeAll
    static void bootstrap() {
        EnglishScreen.load();
    }

    @Test
    void aHeadingWiderThanItsRowIsCutWithAnEllipsis() {
        HeadingRow row = HeadingRow.category(new HeadingRow.Section("demo", "general"), Component.literal("Settings for sleeping players"), Side.RULES,
            text -> text.length() * 6);

        row.place(0, 0, 104);

        assertEquals("Settings for...", row.title().shown());
        assertEquals("Settings for sleeping players", row.title().full());
    }

    @Test
    void aHeadingKeepsItsFullTitleButShowsNothingWiderThanItsRowBeforeTheFirstLayout() {
        HeadingRow row = HeadingRow.mod("demo", Component.literal("Settings for sleeping players"), text -> text.length() * 6);

        assertEquals("", row.title().shown());
        assertEquals("Settings for sleeping players", row.title().full());
    }

    @Test
    void aCategoryHeadingLeavesMoreAirThanAnOptionRowAndAModHeadingMoreStill() {
        HeadingRow category = category(Side.RULES);
        HeadingRow mod = HeadingRow.mod("demo", Component.literal("Demo"), String::length);

        assertTrue(category.height() > OptionList.STACKED_ROW_HEIGHT);
        assertTrue(mod.height() > category.height());
    }

    @Test
    void theSubtitleSaysWhereTheSectionApplies() {
        assertEquals("Server setting", subtitle(Side.RULES));
        assertEquals("Display, for you only", subtitle(Side.DISPLAY));
        assertEquals("On this computer only", subtitle(Side.LOCAL));
    }

    private static String subtitle(Side side) {
        HeadingRow row = category(side);
        row.place(0, 0, 400);
        return row.subtitle().full();
    }

    private static HeadingRow category(Side side) {
        return HeadingRow.category(new HeadingRow.Section("demo", "general"), Component.literal("General"), side, String::length);
    }
}
