package oas.dreyka.oascore.client.screen.row;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.client.gui.components.AbstractWidget;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.client.screen.RowHost;
import oas.dreyka.oascore.client.screen.ScreenLayout;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.client.screen.widget.CommitBox;
import oas.dreyka.oascore.client.screen.widget.popup.Popup;
import oas.dreyka.oascore.client.view.Canvas;
import oas.dreyka.oascore.config.EditOutcome;
import oas.dreyka.oascore.config.sync.payload.OptionSchema;

public abstract class OptionRow extends ListRow {
    public static final int CONTROL_WIDTH = 140;
    protected static final int NUMBER_LENGTH = 32;
    public static final int CONTROL_HEIGHT = ScreenLayout.WIDGET_HEIGHT;

    protected final RowHost host;
    protected final String modId;
    private final ResetButton reset;
    private final RowFace face;
    private OptionSchema option;
    private List<AbstractWidget> widgets = List.of();

    protected OptionRow(RowHost host, String modId, OptionSchema option) {
        this.host = host;
        this.modId = modId;
        this.option = option;
        this.reset = new ResetButton(modId, option, () -> this.option, () -> submit(this.option.defaultText()));
        this.face = new RowFace(new RowText(modId, option, host.getFont()), reset.widget());
        reset.update(this, option);
    }

    protected abstract List<AbstractWidget> controls();

    /** The room the controls ask for. A narrow screen gives less. */
    protected int controlsWidth() {
        return CONTROL_WIDTH;
    }

    protected abstract void placeControls(int x, int y, int width);

    protected abstract void showValue(String text);

    protected void showRefused(String current) {
        showValue(current);
    }

    protected void showRefused(String current, Optional<Refusal> refusal) {
        showRefused(current);
    }

    public Optional<CommitBox> valueBox() {
        return Optional.empty();
    }

    public Optional<Popup> reopen(Popup previous) {
        return Optional.empty();
    }

    /** Another option of the screen holds a new value. */
    public void otherValueChanged() {
    }

    public void flush() {
    }

    /** Escape on a number typed in place of its slider. */
    public boolean cancelEdit() {
        return false;
    }

    /** Enter on a number typed in place of its slider. */
    public boolean confirmEdit() {
        return false;
    }

    public String modId() {
        return modId;
    }

    public String key() {
        return option.key();
    }

    protected OptionSchema option() {
        return option;
    }

    @Override
    public int height() {
        return host.rowHeight();
    }

    @Override
    protected void widthChanged() {
        face.resize(this);
    }

    @Override
    protected void placed() {
        face.place(this);
    }

    @Override
    protected void draw(Canvas canvas, int mouseX, int mouseY, boolean hovered) {
        if (hovered) {
            face.highlight(this, canvas);
        }
        face.draw(this, canvas, mouseX, mouseY);
        if (hovered) {
            face.tooltip(this, canvas, mouseX, mouseY);
        }
    }

    protected void submit(String text) {
        submit(text, () -> { });
    }

    protected void submit(String text, Runnable settled) {
        AtomicBoolean answered = new AtomicBoolean();
        try {
            host.model().editorFor(option).submit(modId, option.key(), text, outcome -> {
                answered.set(true);
                settled.run();
                host.liveRow(this).receive(outcome);
            });
        } catch (IllegalStateException notConnected) {
            if (answered.get()) {
                throw notConnected;
            }
            settled.run();
            showNotSent();
        }
    }

    private void showNotSent() {
        showRefused(option.currentText(), Optional.empty());
        host.showRefusal(ScreenTexts.notSent(host.model().modName(modId), ScreenTexts.optionName(modId, option)));
    }

    private void receive(EditOutcome outcome) {
        if (!outcome.sent()) {
            showNotSent();
            return;
        }
        if (outcome.isAccepted() || !outcome.currentText().isEmpty()) {
            option = option.withCurrent(outcome.currentText());
            host.model().updateCurrent(modId, option, outcome.currentText());
            reset.update(this, option);
        }
        if (outcome.isAccepted()) {
            showValue(outcome.currentText());
            host.valueChanged();
            host.clearRefusal();
            return;
        }
        showRefused(option.currentText(), outcome.refusal());
        outcome.refusal().ifPresent(refusal -> host.showRefusal(
            ScreenTexts.refusal(host.model().modName(modId), ScreenTexts.optionName(modId, option), refusal)));
    }

    protected void controlsChanged() {
        widgets = List.of();
    }

    @Override
    public List<AbstractWidget> widgets() {
        if (widgets.isEmpty()) {
            List<AbstractWidget> all = new ArrayList<>(controls());
            all.add(reset.widget());
            widgets = List.copyOf(all);
        }
        return widgets;
    }
}
