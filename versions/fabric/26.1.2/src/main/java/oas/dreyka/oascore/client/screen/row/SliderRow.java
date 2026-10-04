package oas.dreyka.oascore.client.screen.row;

import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.components.AbstractWidget;
import oas.dreyka.oascore.client.screen.RowHost;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.client.screen.widget.CommitBox;
import oas.dreyka.oascore.client.screen.widget.NumberSlider;
import oas.dreyka.oascore.client.screen.widget.SliderScale;
import oas.dreyka.oascore.config.sync.payload.OptionSchema;

public final class SliderRow extends OptionRow {
    private static final int SLIDER_WIDTH = 90;
    private static final int GAP = 4;

    private final NumberSlider slider;
    private final CommitBox box;

    public SliderRow(RowHost host, String modId, OptionSchema option) {
        super(host, modId, option);
        this.box = new CommitBox(host.getFont(), ScreenTexts.optionName(modId, option), CONTROL_WIDTH - SLIDER_WIDTH - GAP,
            NUMBER_LENGTH, this::submit);
        this.slider = new NumberSlider(ScreenTexts.optionName(modId, option), SliderScale.of(option), SLIDER_WIDTH, box::preview, this::submit);
        showValue(option.currentText());
    }

    @Override
    protected List<AbstractWidget> controls() {
        return List.of(slider, box);
    }

    @Override
    protected void placeControls(int x, int y, int width) {
        slider.setPosition(x, y);
        slider.setWidth(width - box.getWidth() - GAP);
        box.setPosition(x + width - box.getWidth(), y);
    }

    @Override
    protected void showValue(String text) {
        slider.showText(text);
        box.show(text);
    }

    @Override
    protected void showRefused(String current) {
        slider.refuse(current);
        box.refuse(current);
    }

    @Override
    public Optional<CommitBox> valueBox() {
        return Optional.of(box);
    }
}
