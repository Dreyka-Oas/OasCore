package oas.dreyka.oascore.client.screen.column;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.function.ToIntFunction;
import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.Test;

class ColumnLabelTest {
    private static final ToIntFunction<String> SIX_WIDE = text -> text.length() * 6;
    private static final String LONG_TITLE = "Settings for sleeping players";

    @Test
    void aCategoryShowsNothingWiderThanItsRowBeforeTheFirstLayout() {
        CategoryItem item = new CategoryItem("demo", "general", Component.literal(LONG_TITLE), SIX_WIDE,
            (modId, category) -> { }, (modId, category) -> false);

        assertEquals("", item.label().shown());
        assertEquals(LONG_TITLE, item.label().full());
    }

    @Test
    void aModShowsNothingWiderThanItsRowBeforeTheFirstLayout() {
        ModItem item = new ModItem("demo", LONG_TITLE, " (3)", SIX_WIDE, modId -> { });

        assertEquals("", item.label().shown());
        assertEquals(LONG_TITLE + " (3)", item.label().full());
    }

    @Test
    void aLaidOutModNameIsCutAndKeepsItsCount() {
        ModItem item = new ModItem("demo", LONG_TITLE, " (3)", SIX_WIDE, modId -> { });

        item.place(0, 0, 140);

        assertEquals("Settings for... (3)", item.label().shown());
    }
}
