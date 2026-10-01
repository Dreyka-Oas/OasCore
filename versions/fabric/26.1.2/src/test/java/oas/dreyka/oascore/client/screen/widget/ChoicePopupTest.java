package oas.dreyka.oascore.client.screen.widget;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class ChoicePopupTest {
    private static final int SCREEN_HEIGHT = 240;

    private final List<Integer> picked = new ArrayList<>();

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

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

    @Test
    void enterPicksTheRowUnderThePointer() {
        ChoicePopup popup = popup(3);

        popup.hover(20, popup.rowTop(2) + 1);
        popup.pickHighlighted();

        assertEquals(List.of(2), picked);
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
        Button anchor = Button.builder(Component.empty(), pressed -> {
        }).bounds(10, 100, 140, 20).build();
        List<Component> names = IntStream.range(0, count).mapToObj(index -> (Component) Component.literal("Choice " + index))
            .toList();
        ChoicePopup popup = new ChoicePopup(anchor, names, 0, picked::add);
        popup.fit(SCREEN_HEIGHT);
        return popup;
    }

    private static void assertRowsInsideTheScreen(ChoicePopup popup) {
        popup.drawnRows().forEach(index -> assertTrue(popup.rowTop(index) >= 0
            && popup.rowTop(index) + ChoicePopup.ITEM_HEIGHT <= SCREEN_HEIGHT, "row " + index + " at " + popup.rowTop(index)));
    }
}
