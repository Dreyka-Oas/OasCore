package oas.dreyka.oascore.client.screen.widget.popup;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import oas.dreyka.oascore.client.view.KeyPress;
import oas.dreyka.oascore.config.fixture.GameBoot;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Checks that a still pointer leaves the keyboard choice alone. */
class ChoicePointerTest {
    private final List<Integer> picked = new ArrayList<>();

    @BeforeAll
    static void bootstrap() {
        GameBoot.start();
    }

    @Test
    void aPointerAlreadyOverTheListWhenItOpensLeavesTheKeyboardHighlight() {
        ChoicePopup popup = popup();
        int still = popup.rowTop(3) + 1;

        popup.follow(20, still);
        popup.move(1);
        popup.follow(20, still);
        pressEnter(popup);

        assertEquals(List.of(1), picked);
    }

    @Test
    void aRebuiltPopupKeepsTheKeyboardHighlightUnderAStillPointer() {
        ChoicePopup before = popup();
        int still = before.rowTop(3) + 1;
        before.follow(20, still);
        before.move(1);
        ChoicePopup after = popup();
        after.keepPlace(before);

        after.follow(20, still);
        pressEnter(after);

        assertEquals(List.of(1), picked);
    }

    @Test
    void aRealMoveTakesTheHighlight() {
        ChoicePopup popup = popup();
        popup.follow(20, popup.rowTop(3) + 1);

        popup.follow(20, popup.rowTop(2) + 1);
        pressEnter(popup);

        assertEquals(List.of(2), picked);
    }

    private ChoicePopup popup() {
        return TestChoices.fitted(100, 5, 240, picked::add);
    }

    private static void pressEnter(ChoicePopup popup) {
        popup.keyPressed(KeyPress.of(InputConstants.KEY_RETURN));
    }
}
