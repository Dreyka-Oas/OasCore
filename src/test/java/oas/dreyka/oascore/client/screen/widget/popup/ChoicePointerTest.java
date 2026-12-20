package oas.dreyka.oascore.client.screen.widget.popup;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.server.Bootstrap;
import oas.dreyka.oascore.client.view.KeyPress;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class ChoicePointerTest {
    private final List<Integer> picked = new ArrayList<>();

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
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
        Button anchor = Button.builder(Component.empty(), pressed -> {
        }).bounds(10, 100, 140, 20).build();
        List<Component> names = IntStream.range(0, 5).mapToObj(index -> (Component) Component.literal("Choice " + index))
            .toList();
        ChoicePopup popup = new ChoicePopup("demo", "sendMode", anchor, names, 0, picked::add);
        popup.fit(240);
        return popup;
    }

    private static void pressEnter(ChoicePopup popup) {
        popup.keyPressed(KeyPress.of(InputConstants.KEY_RETURN));
    }
}
