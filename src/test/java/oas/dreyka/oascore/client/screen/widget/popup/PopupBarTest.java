package oas.dreyka.oascore.client.screen.widget.popup;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import oas.dreyka.oascore.client.screen.widget.popup.bar.Bar;
import oas.dreyka.oascore.client.screen.widget.popup.bar.BarDrag;
import oas.dreyka.oascore.config.fixture.GameBoot;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** The drop-down list shows a bar the mouse can hold only when it has more lines than room. */
class PopupBarTest {
    @BeforeAll
    static void bootstrap() {
        GameBoot.start();
    }

    @Test
    void aLongDropDownFollowsItsHeldBar() {
        ChoicePopup popup = TestChoices.fitted(100, 50, 240, picked -> {
        });
        Bar bar = popup.bar().orElseThrow();
        BarDrag hand = new BarDrag();
        assertTrue(hand.press(bar.left(), bar.top(), bar));
        hand.drag(10_000, popup.bar().orElseThrow());
        Bar end = popup.bar().orElseThrow();
        assertTrue(end.handleTop() + end.handleHeight() == end.top() + end.height());
    }

    @Test
    void aShortDropDownHasNoBar() {
        assertFalse(TestChoices.fitted(100, 2, 240, picked -> {
        }).bar().isPresent());
    }
}
