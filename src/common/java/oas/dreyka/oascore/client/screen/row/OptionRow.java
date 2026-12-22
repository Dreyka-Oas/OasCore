package oas.dreyka.oascore.client.screen.row;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.components.AbstractWidget;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.client.screen.RowHost;
import oas.dreyka.oascore.client.screen.ScreenLayout;
import oas.dreyka.oascore.client.screen.widget.CommitBox;
import oas.dreyka.oascore.client.screen.widget.popup.Popup;
import oas.dreyka.oascore.client.view.Canvas;
import oas.dreyka.oascore.config.sync.payload.schema.OptionSchema;

/** One option of the list: its name, its controls and its reset button. */
public abstract class OptionRow extends ListRow {
    public static final int CONTROL_WIDTH = 140;
    protected static final int NUMBER_LENGTH = 32;
    public static final int CONTROL_HEIGHT = ScreenLayout.WIDGET_HEIGHT;

    protected final RowHost host;
    protected final String modId;
    final OptionEdit edit;
    private final RowFace face;
    private List<AbstractWidget> widgets = List.of();

    protected OptionRow(RowHost host, String modId, OptionSchema option) {
        this.host = host;
        this.modId = modId;
        this.edit = new OptionEdit(this, host, modId, option);
        this.face = new RowFace(new RowText(modId, option, host.getFont()), edit.reset().widget());
        edit.reset().update(this, option);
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
        return edit.option().key();
    }

    protected OptionSchema option() {
        return edit.option();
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
        edit.submit(text, settled);
    }

    protected void controlsChanged() {
        widgets = List.of();
    }

    @Override
    public List<AbstractWidget> widgets() {
        if (widgets.isEmpty()) {
            List<AbstractWidget> all = new ArrayList<>(controls());
            all.add(edit.reset().widget());
            widgets = List.copyOf(all);
        }
        return widgets;
    }
}
