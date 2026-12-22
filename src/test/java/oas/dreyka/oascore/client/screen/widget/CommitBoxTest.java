package oas.dreyka.oascore.client.screen.widget;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.EnglishScreen;
import oas.dreyka.oascore.client.screen.row.TestFont;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static oas.dreyka.oascore.config.fixture.TestLetters.OUTSIDE_THE_BASIC_PLANE;

/** Checks that the text box counts whole characters. */
class CommitBoxTest {
    @BeforeAll
    static void bootstrap() {
        EnglishScreen.load();
    }

    @Test
    void typingCountsACharacterOutsideTheBasicPlaneOnce() {
        CommitBox box = box(3);

        box.insertText(OUTSIDE_THE_BASIC_PLANE.repeat(4));

        assertEquals(OUTSIDE_THE_BASIC_PLANE.repeat(3), box.getValue());
    }

    @Test
    void aShownValueIsCutBetweenCharacters() {
        CommitBox box = box(3);

        box.setValue(OUTSIDE_THE_BASIC_PLANE.repeat(4));

        assertEquals(OUTSIDE_THE_BASIC_PLANE.repeat(3), box.getValue());
    }

    @Test
    void aFullBoxTakesNothingMore() {
        CommitBox box = box(2);
        box.insertText(OUTSIDE_THE_BASIC_PLANE.repeat(2));

        box.insertText("a");

        assertEquals(OUTSIDE_THE_BASIC_PLANE.repeat(2), box.getValue());
    }

    private static CommitBox box(int maxLength) {
        CommitBox box = new CommitBox(TestFont.fixedWidth(), Component.literal("Name"), 120, text -> {
        });
        box.setMaxLength(maxLength);
        return box;
    }
}
