package oas.dreyka.oascore.client.screen.row;

import java.util.List;
import java.util.stream.IntStream;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.RowHost;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.client.screen.widget.ChoicePopup;
import oas.dreyka.oascore.config.sync.payload.OptionSchema;

public final class ChoiceRow extends OptionRow {
    private static final String ARROW = " ▼";

    private final Button button;

    public ChoiceRow(RowHost host, String modId, OptionSchema option) {
        super(host, modId, option);
        this.button = Button.builder(Component.empty(), pressed -> openChoices())
            .size(CONTROL_WIDTH, 20)
            .createNarration(message -> AbstractWidget.wrapDefaultNarrationMessage(CommonComponents.optionNameValue(
                ScreenTexts.optionName(modId, option()), ScreenTexts.value(modId, option(), option().currentText()))))
            .build();
        showValue(option.currentText());
    }

    private void openChoices() {
        OptionSchema option = option();
        List<Component> names = IntStream.range(0, option.choices().size())
            .mapToObj(index -> ScreenTexts.choiceName(modId, option, index))
            .toList();
        int selected = option.choices().indexOf(option.currentText());
        host.openPopup(new ChoicePopup(button, names, selected, index -> pick(option.choices().get(index))));
    }

    private void pick(String choice) {
        if (!choice.equals(option().currentText())) {
            submit(choice);
        }
    }

    @Override
    protected List<AbstractWidget> controls() {
        return List.of(button);
    }

    @Override
    protected void placeControls(int x, int y, int width) {
        button.setPosition(x, y);
        button.setWidth(width);
    }

    @Override
    protected void showValue(String text) {
        button.setMessage(ScreenTexts.value(modId, option(), text).copy().append(ARROW));
    }
}
