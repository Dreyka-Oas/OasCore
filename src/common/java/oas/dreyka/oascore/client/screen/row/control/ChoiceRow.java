package oas.dreyka.oascore.client.screen.row.control;

import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.RowHost;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.client.screen.row.OptionRow;
import oas.dreyka.oascore.client.screen.widget.ChoiceButton;
import oas.dreyka.oascore.client.screen.widget.popup.ChoicePopup;
import oas.dreyka.oascore.client.screen.widget.popup.Choices;
import oas.dreyka.oascore.client.screen.widget.popup.Popup;
import oas.dreyka.oascore.config.sync.payload.schema.OptionSchema;

/** A row with a button that opens the possible choices. */
public final class ChoiceRow extends OptionRow {
    private final ChoiceButton button;

    public ChoiceRow(RowHost host, String modId, OptionSchema option) {
        super(host, modId, option);
        this.button = new ChoiceButton(CONTROL_WIDTH, () -> host.openPopup(choices()),
            () -> CommonComponents.optionNameValue(
                ScreenTexts.optionName(modId, option()), ScreenTexts.value(modId, option(), option().currentText())));
        showValue(option.currentText());
    }

    @Override
    public Optional<Popup> reopen(Popup previous) {
        ChoicePopup popup = choices();
        popup.keepPlace(previous);
        return Optional.of(popup);
    }

    private ChoicePopup choices() {
        OptionSchema option = option();
        List<Component> names = IntStream.range(0, option.choices().size())
            .mapToObj(index -> ScreenTexts.choiceName(modId, option, index))
            .toList();
        int selected = option.choices().indexOf(option.currentText());
        return new ChoicePopup(modId, option.key(), button, new Choices(names, selected, index -> pick(option.choices().get(index))));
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
        button.setMessage(ScreenTexts.value(modId, option(), text));
    }
}
