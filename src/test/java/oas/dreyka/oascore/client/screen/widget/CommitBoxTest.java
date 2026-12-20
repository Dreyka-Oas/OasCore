package oas.dreyka.oascore.client.screen.widget;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.EnglishScreen;
import oas.dreyka.oascore.client.screen.row.TestFont;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class CommitBoxTest {
    private static final String CLEF = "𝄞";

    @BeforeAll
    static void bootstrap() {
        EnglishScreen.load();
    }

    @Test
    void typingCountsACharacterOutsideTheBasicPlaneOnce() {
        CommitBox box = box(3);

        box.insertText(CLEF.repeat(4));

        assertEquals(CLEF.repeat(3), box.getValue());
    }

    @Test
    void aShownValueIsCutBetweenCharacters() {
        CommitBox box = box(3);

        box.setValue(CLEF.repeat(4));

        assertEquals(CLEF.repeat(3), box.getValue());
    }

    @Test
    void aFullBoxTakesNothingMore() {
        CommitBox box = box(2);
        box.insertText(CLEF.repeat(2));

        box.insertText("a");

        assertEquals(CLEF.repeat(2), box.getValue());
    }

    private static CommitBox box(int maxLength) {
        return new CommitBox(TestFont.fixedWidth(), Component.literal("Name"), 120, maxLength, text -> {
        });
    }
}
