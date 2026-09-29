package oas.dreyka.oascore.client.screen.widget;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ChoicePopupTest {
    @Test
    void thePopupOpensBelowWhenThereIsRoom() {
        assertEquals(70, ChoicePopup.top(50, 70, 42, 240));
    }

    @Test
    void thePopupOpensAboveNearTheBottom() {
        assertEquals(158, ChoicePopup.top(200, 220, 42, 240));
    }

    @Test
    void aLongPopupStaysInsideTheScreen() {
        assertEquals(0, ChoicePopup.top(100, 120, 200, 240));
        assertEquals(0, ChoicePopup.top(100, 120, 300, 240));
    }
}
