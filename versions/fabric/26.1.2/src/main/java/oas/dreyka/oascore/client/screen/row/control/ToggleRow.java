package oas.dreyka.oascore.client.screen.row.control;

import java.util.List;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.RowHost;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.client.screen.row.OptionRow;
import oas.dreyka.oascore.config.sync.payload.OptionSchema;

public final class ToggleRow extends OptionRow {
    private static final int OFF_COLOR = ScreenTexts.GREY & 0xFFFFFF;
    private static final Component OFF = CommonComponents.OPTION_OFF.copy().withColor(OFF_COLOR);

    private final CycleButton<Boolean> toggle;

    public ToggleRow(RowHost host, String modId, OptionSchema option) {
        super(host, modId, option);
        this.toggle = CycleButton.booleanBuilder(CommonComponents.OPTION_ON, OFF, Boolean.parseBoolean(option.currentText()))
            .displayOnlyValue()
            .create(0, 0, CONTROL_WIDTH, 20, ScreenTexts.optionName(modId, option),
                (button, on) -> submit(Boolean.toString(on)));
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
        toggle.setValue(Boolean.parseBoolean(text));
    }
}
