package oas.dreyka.oascore.client.screen.widget.popup;

import java.util.List;
import java.util.function.IntConsumer;
import java.util.stream.IntStream;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** Popups of choices ready for the tests. */
final class TestChoices {
    private static final int ANCHOR_LEFT = 10;
    private static final int ANCHOR_WIDTH = 140;
    private static final int ANCHOR_HEIGHT = 20;

    private TestChoices() {
    }

    static ChoicePopup fitted(int anchorTop, int count, int screenHeight, IntConsumer onPick) {
        Button anchor = Button.builder(Component.empty(), pressed -> {
        }).bounds(ANCHOR_LEFT, anchorTop, ANCHOR_WIDTH, ANCHOR_HEIGHT).build();
        List<Component> names = IntStream.range(0, count).mapToObj(index -> (Component) Component.literal("Choice " + index))
            .toList();
        ChoicePopup popup = choices(anchor, names, 0, onPick);
        popup.fit(screenHeight);
        return popup;
    }

    static ChoicePopup choices(Button anchor, List<Component> names, int selected, IntConsumer onPick) {
        return new ChoicePopup("demo", "sendMode", anchor, new Choices(names, selected, onPick));
    }
}
