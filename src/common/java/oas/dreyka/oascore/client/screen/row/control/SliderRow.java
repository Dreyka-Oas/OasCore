package oas.dreyka.oascore.client.screen.row.control;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.components.AbstractWidget;
import oas.dreyka.oascore.client.screen.RowHost;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.client.screen.row.OptionRow;
import oas.dreyka.oascore.client.screen.widget.CommitBox;
import oas.dreyka.oascore.client.screen.widget.NumberSlider;
import oas.dreyka.oascore.client.screen.widget.SliderActions;
import oas.dreyka.oascore.client.screen.widget.SliderScale;
import oas.dreyka.oascore.client.view.KeyPress;
import oas.dreyka.oascore.config.sync.payload.schema.OptionSchema;

/** A row with a slider, replaced by a text field to type an exact number. */
public final class SliderRow extends OptionRow {
    private final NumberSlider slider;
    private final CommitBox box;
    private boolean exact;
    private boolean clicking;
    private boolean exactAfterClick;

    public SliderRow(RowHost host, String modId, OptionSchema option) {
        super(host, modId, option);
        this.box = new CommitBox(host.getFont(), ScreenTexts.optionName(modId, option), CONTROL_WIDTH, this::submit);
        box.setMaxLength(NUMBER_LENGTH);
        this.slider = new NumberSlider(ScreenTexts.optionName(modId, option), SliderScale.of(option), CONTROL_WIDTH,
            SliderActions.of(this::submit, this::askExact));
        box.whenFocusLost(this::leaveExact);
        showValue(option.currentText());
    }

    @Override
    protected List<AbstractWidget> controls() {
        return List.of(exact ? box : slider);
    }

    @Override
    protected void placeControls(int x, int y, int width) {
        slider.setPosition(x, y);
        slider.setWidth(width);
        box.setPosition(x, y);
        box.setWidth(width);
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

    @Override
    protected void beforeClick() {
        clicking = true;
    }

    @Override
    protected void afterClick() {
        clicking = false;
        if (exactAfterClick) {
            exactAfterClick = false;
            enterExact();
        }
    }

    @Override
    public boolean confirmEdit() {
        if (!exact) {
            return false;
        }
        box.press(KeyPress.of(InputConstants.KEY_RETURN));
        focus(slider);
        return true;
    }

    @Override
    public void flush() {
        slider.flush();
    }

    @Override
    public boolean cancelEdit() {
        if (!exact) {
            return false;
        }
        box.show(slider.valueText());
        focus(slider);
        return true;
    }

    private void askExact() {
        if (clicking) {
            exactAfterClick = true;
        } else {
            enterExact();
        }
    }

    private void enterExact() {
        box.show(slider.valueText());
        exact = true;
        controlsChanged();
        focus(box);
        box.selectAll();
    }

    private void leaveExact() {
        exact = false;
        controlsChanged();
    }
}
