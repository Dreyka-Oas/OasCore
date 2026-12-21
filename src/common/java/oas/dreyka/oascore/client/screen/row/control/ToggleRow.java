package oas.dreyka.oascore.client.screen.row.control;

import java.util.List;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.RowHost;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.client.screen.row.OptionRow;
import oas.dreyka.oascore.client.view.ButtonPress;
import oas.dreyka.oascore.client.view.TextButton;
import oas.dreyka.oascore.config.sync.payload.schema.OptionSchema;

/** A yes or no option: a button that says which, a click turns it over. */
public final class ToggleRow extends OptionRow {
    private static final Component OFF =
        CommonComponents.OPTION_OFF.copy().withStyle(style -> style.withColor(ScreenTexts.GREY_RGB));

    private final TextButton toggle;
    private boolean on;

    public ToggleRow(RowHost host, String modId, OptionSchema option) {
        super(host, modId, option);
        this.toggle = new TextButton(CONTROL_WIDTH, CONTROL_HEIGHT, CommonComponents.EMPTY, new ButtonPress(this::turn,
            () -> CommonComponents.optionNameValue(ScreenTexts.optionName(modId, option), CommonComponents.optionStatus(on))));
        showValue(option.currentText());
    }

    @Override
    protected List<AbstractWidget> controls() {
        return List.of(toggle);
    }

    @Override
    protected void placeControls(int x, int y, int width) {
        toggle.setPosition(x, y);
        toggle.setWidth(width);
    }

    @Override
    protected void showValue(String text) {
        on = Boolean.parseBoolean(text);
        toggle.setMessage(on ? CommonComponents.OPTION_ON : OFF);
    }

    private void turn() {
        showValue(Boolean.toString(!on));
        submit(Boolean.toString(on));
    }
}
