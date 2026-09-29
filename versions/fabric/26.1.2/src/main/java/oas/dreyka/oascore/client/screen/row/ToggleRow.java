package oas.dreyka.oascore.client.screen.row;

import java.util.List;
import net.minecraft.client.gui.components.AbstractWidget;
import oas.dreyka.oascore.client.screen.RowHost;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.client.screen.widget.ToggleSwitch;
import oas.dreyka.oascore.config.sync.payload.OptionSchema;

public final class ToggleRow extends OptionRow {
    private final ToggleSwitch toggle;

    public ToggleRow(RowHost host, String modId, OptionSchema option) {
        super(host, modId, option);
        this.toggle = new ToggleSwitch(ScreenTexts.optionName(modId, option),
            Boolean.parseBoolean(option.currentText()), on -> submit(Boolean.toString(on)));
    }

    @Override
    protected List<AbstractWidget> controls() {
        return List.of(toggle);
    }

    @Override
    protected void placeControls(int x, int y) {
        toggle.setPosition(x + CONTROL_WIDTH - ToggleSwitch.WIDTH, y + (20 - ToggleSwitch.HEIGHT) / 2);
    }

    @Override
    protected void showValue(String text) {
        toggle.setOn(Boolean.parseBoolean(text));
    }

    @Override
    protected void markRefused(boolean refused) {
        if (refused) {
            toggle.setOn(Boolean.parseBoolean(option().currentText()));
        }
    }
}
