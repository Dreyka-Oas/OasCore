package oas.dreyka.oascore.client.screen.row;

import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import oas.dreyka.oascore.client.screen.RowHost;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.client.screen.widget.CommitBox;
import oas.dreyka.oascore.client.screen.widget.NumberSlider;
import oas.dreyka.oascore.client.screen.widget.SliderScale;
import oas.dreyka.oascore.config.sync.payload.OptionSchema;

public final class SliderRow extends OptionRow {
    private final NumberSlider slider;
    private final CommitBox box;
    private boolean exact;
    private boolean clicking;
    private boolean exactAfterClick;

    public SliderRow(RowHost host, String modId, OptionSchema option) {
        super(host, modId, option);
        this.box = new CommitBox(host.getFont(), ScreenTexts.optionName(modId, option), CONTROL_WIDTH, NUMBER_LENGTH,
            this::submit);
        this.slider = new NumberSlider(ScreenTexts.optionName(modId, option), SliderScale.of(option), CONTROL_WIDTH,
            this::submit, this::askExact);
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

    // The list focuses the clicked slider once its click returns, which would close a box opened during it.
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        clicking = true;
        boolean handled = super.mouseClicked(event, doubleClick);
        clicking = false;
        if (exactAfterClick) {
            exactAfterClick = false;
            enterExact();
        }
        return handled;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (exact && event.isConfirmation()) {
            box.keyPressed(event);
            setFocused(slider);
            return true;
        }
        return super.keyPressed(event);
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
        setFocused(slider);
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
        setFocused(box);
        box.moveCursorToEnd(false);
        box.setHighlightPos(0);
    }

    private void leaveExact() {
        exact = false;
        controlsChanged();
    }
}
