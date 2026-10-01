package oas.dreyka.oascore.client.screen.row;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.EnglishScreen;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class HeadingRowTest {
    @BeforeAll
    static void bootstrap() {
        EnglishScreen.load();
    }

    @Test
    void aHeadingWiderThanItsRowIsCutWithAnEllipsis() {
        HeadingRow row = HeadingRow.category("demo", "general", Component.literal("Settings for sleeping players"),
            text -> text.length() * 6);

        row.setWidth(104);

        assertEquals("Settings for...", row.title().shown());
        assertEquals("Settings for sleeping players", row.title().full());
    }
}
