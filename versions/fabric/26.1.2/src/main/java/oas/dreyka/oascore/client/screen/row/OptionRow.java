package oas.dreyka.oascore.client.screen.row;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.client.screen.RowHost;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.client.screen.widget.CommitBox;
import oas.dreyka.oascore.client.screen.widget.popup.Popup;
import oas.dreyka.oascore.config.EditOutcome;
import oas.dreyka.oascore.config.sync.payload.OptionSchema;

public abstract class OptionRow extends ListRow {
    public static final int CONTROL_WIDTH = 140;
    protected static final int NUMBER_LENGTH = 32;
    static final int CONTROL_HEIGHT = 20;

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
        this.face = new RowFace(new RowText(modId, option), reset.widget());
        reset.update(this, option);
    }

    protected abstract List<AbstractWidget> controls();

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

    public void flush() {
    }

    public boolean cancelEdit() {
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
    public List<? extends GuiEventListener> children() {
        return widgets();
    }

    @Override
    public List<? extends NarratableEntry> narratables() {
        return widgets();
    }

    @Override
    public void setWidth(int width) {
        super.setWidth(width);
        face.resize(getContentWidth());
    }

    @Override
    public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float a) {
        face.draw(this, graphics, mouseX, mouseY, hovered, a);
    }

    protected void submit(String text) {
        submit(text, () -> { });
    }

    protected void submit(String text, Runnable settled) {
        try {
            host.model().editorFor(option).submit(modId, option.key(), text, outcome -> {
                settled.run();
                host.liveRow(this).receive(outcome);
            });
        } catch (IllegalStateException notConnected) {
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

    List<AbstractWidget> widgets() {
        if (widgets.isEmpty()) {
            List<AbstractWidget> all = new ArrayList<>(controls());
            all.add(reset.widget());
            widgets = List.copyOf(all);
        }
        return widgets;
    }
}
