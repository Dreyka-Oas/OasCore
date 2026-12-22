package oas.dreyka.oascore.client.screen.widget.popup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import oas.dreyka.oascore.client.view.KeyPress;
import oas.dreyka.oascore.config.fixture.GameBoot;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Checks where the popup of choices opens and how a choice is picked. */
class ChoicePopupTest {
    private static final int SCREEN_HEIGHT = 240;

    private final List<Integer> picked = new ArrayList<>();

    @BeforeAll
    static void bootstrap() {
        GameBoot.start();
    }

    @Test
    void thePopupOpensBelowWhenThereIsRoom() {
        assertEquals(70, ChoiceWindow.top(50, 70, 42, 240));
    }

    @Test
    void thePopupOpensAboveNearTheBottom() {
        assertEquals(158, ChoiceWindow.top(200, 220, 42, 240));
    }

    @Test
    void aLongPopupStaysInsideTheScreen() {
        assertEquals(0, ChoiceWindow.top(100, 120, 200, 240));
        assertEquals(0, ChoiceWindow.top(100, 120, 300, 240));
    }

    @Test
    void aLongListNearTheBottomOpensAboveAndKeepsClearOfItsButton() {
        ChoicePopup popup = TestChoices.fitted(180, 30, SCREEN_HEIGHT, picked::add);

        popup.drawnRows().forEach(index -> assertTrue(popup.rowTop(index) >= 0
            && popup.rowTop(index) + ChoiceWindow.ITEM_HEIGHT <= 180, "row " + index + " at " + popup.rowTop(index)));
        assertTrue(popup.drawnRows().count() > 1);
    }

    @Test
    void enterPicksTheRowUnderThePointer() {
        ChoicePopup popup = popup(3);

        popup.hover(20, popup.rowTop(2) + 1);
        popup.keyPressed(KeyPress.of(InputConstants.KEY_RETURN));

        assertEquals(List.of(2), picked);
    }

    @Test
    void aClickOnAnEntryPicksItAndClosesThePopup() {
        ChoicePopup popup = popup(3);

        assertTrue(popup.mouseClicked(20, popup.rowTop(1) + 1));

        assertEquals(List.of(1), picked);
        assertTrue(popup.isClosed());
    }

    @Test
    void aClickOnTheScrollbarKeepsThePopupOpen() {
        ChoicePopup popup = popup(30);

        assertTrue(popup.mouseClicked(145, popup.rowTop(popup.drawnRows().findFirst().orElseThrow()) + 1));

        assertEquals(List.of(), picked);
        assertFalse(popup.isClosed());
    }

    @Test
    void aClickOutsideIsNotThePopups() {
        ChoicePopup popup = popup(3);

        assertFalse(popup.mouseClicked(200, popup.rowTop(0) + 1));
        assertEquals(List.of(), picked);
    }

    @Test
    void theWheelScrollsALongListWithoutPicking() {
        ChoicePopup popup = popup(30);
        int first = popup.drawnRows().findFirst().orElseThrow();

        assertTrue(popup.mouseScrolled(20, popup.rowTop(first) + 1, -1));

        assertEquals(first + 1, popup.drawnRows().findFirst().orElseThrow());
        assertEquals(List.of(), picked);
    }

    @Test
    void aListTallerThanTheScreenDrawsWhatFitsAndFollowsTheHighlight() {
        ChoicePopup popup = popup(30);
        assertRowsInsideTheScreen(popup);

        popup.move(29);

        assertTrue(popup.drawnRows().anyMatch(index -> index == 29));
        assertRowsInsideTheScreen(popup);
    }

    private ChoicePopup popup(int count) {
        return TestChoices.fitted(100, count, SCREEN_HEIGHT, picked::add);
    }

    private static void assertRowsInsideTheScreen(ChoicePopup popup) {
        popup.drawnRows().forEach(index -> assertTrue(popup.rowTop(index) >= 0
            && popup.rowTop(index) + ChoiceWindow.ITEM_HEIGHT <= SCREEN_HEIGHT, "row " + index + " at " + popup.rowTop(index)));
    }
}
