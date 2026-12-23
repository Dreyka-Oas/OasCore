package oas.dreyka.oascore.client.screen.widget.popup.entries;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.row.TestFont;
import oas.dreyka.oascore.config.fixture.GameBoot;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Checks where the list panel opens and how it scrolls. */
class EntriesLayoutTest {
    private static final int SCREEN_HEIGHT = 240;
    private static final int REFUSAL_ROOM = 3;

    @BeforeAll
    static void bootstrap() {
        GameBoot.start();
    }

    @Test
    void aShortListOpensUnderItsFieldWithEveryEntryShown() {
        EntriesLayout layout = fitted(50, new Shown(5, false, 0));
        assertEquals(70, layout.top());
        assertEquals(5, layout.rows());
        assertEquals(108, layout.height());
        assertEquals(154, layout.boxTop());
        assertEquals(177, layout.tailTop());
        assertFalse(layout.scrolls());
    }

    @Test
    void aLongListNearTheBottomOpensAboveAndScrolls() {
        EntriesLayout layout = fitted(200, new Shown(20, false, 0));
        assertEquals(44, layout.top());
        assertEquals(EntriesLayout.MOST_LINES, layout.rows());
        assertEquals(156, layout.height());
        assertTrue(layout.scrolls());
    }

    @Test
    void aFullListMakesRoomForTheCountAboveTheBox() {
        EntriesLayout layout = fitted(50, new Shown(5, true, 0));
        assertEquals(166, layout.boxTop());
    }

    @Test
    void refusalLinesLengthenThePanel() {
        EntriesLayout layout = fitted(50, new Shown(5, false, 2));
        assertEquals(108 + 3 + 2 * 12, layout.height());
    }

    @Test
    void thePointerFindsTheEntryUnderIt() {
        EntriesLayout layout = fitted(50, new Shown(5, false, 0));
        assertEquals(2, layout.entryAt(20, 107));
        assertEquals(-1, layout.entryAt(205, 107));
        assertEquals(-1, layout.entryAt(20, 160));
    }

    @Test
    void scrollingStopsAtBothEndsAndMovesTheLines() {
        EntriesLayout layout = fitted(200, new Shown(20, false, 0));
        layout.scrollTo(-1);
        assertEquals(0, layout.first());
        for (int step = 0; step < 30; step++) {
            layout.scrollTo(layout.first() + 1);
        }
        assertEquals(12, layout.first());
        assertEquals(new ScreenRectangle(10, 48, 186, 16), layout.line(12));
    }

    @Test
    void theScrollbarHandleFollowsTheFirstLine() {
        EntriesLayout layout = fitted(200, new Shown(20, false, 0));
        EntriesLines lines = new EntriesLines(layout, TestFont.fixedWidth(), id -> false);
        assertEquals(51, lines.handleHeight());
        assertEquals(48, lines.handleTop());
        for (int step = 0; step < 12; step++) {
            layout.scrollTo(layout.first() + 1);
        }
        assertEquals(125, lines.handleTop());
        lines.bar().orElseThrow().move().accept(0);
        assertEquals(48, lines.handleTop());
        lines.bar().orElseThrow().move().accept(lines.bar().orElseThrow().lastFirst());
        assertEquals(125, lines.handleTop());
    }

    private static EntriesLayout fitted(int anchorTop, Shown shown) {
        Button anchor = Button.builder(Component.empty(), pressed -> {
        }).bounds(10, anchorTop, 200, 20).build();
        EntriesLayout layout = new EntriesLayout(anchor, shown);
        layout.fit(SCREEN_HEIGHT);
        return layout;
    }

    private record Shown(int count, boolean full, int tailLines) implements EntriesContent {
        @Override
        public int tailRoom() {
            return REFUSAL_ROOM;
        }
    }
}
