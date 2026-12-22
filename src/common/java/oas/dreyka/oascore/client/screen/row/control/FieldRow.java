package oas.dreyka.oascore.client.screen.row.control;

import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.components.AbstractWidget;
import oas.dreyka.oascore.client.screen.RowHost;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.client.screen.row.OptionRow;
import oas.dreyka.oascore.client.screen.widget.CommitBox;
import oas.dreyka.oascore.config.sync.payload.schema.OptionSchema;

/** A row with a text field. */
public final class FieldRow extends OptionRow {
    private final CommitBox box;

    public FieldRow(RowHost host, String modId, OptionSchema option) {
        super(host, modId, option);
        int maxLength = option.kind() == OptionSchema.Kind.TEXT ? option.maxLength() : NUMBER_LENGTH;
        this.box = new CommitBox(host.getFont(), ScreenTexts.optionName(modId, option), CONTROL_WIDTH, this::submit);
        box.setMaxLength(maxLength);
        box.show(option.currentText());
    }

    @Override
    protected List<AbstractWidget> controls() {
        return List.of(box);
    }

    @Override
    protected void placeControls(int x, int y, int width) {
        box.setPosition(x, y);
        box.setWidth(width);
    }

    @Override
    protected void showValue(String text) {
        box.show(text);
    }

    @Override
    protected void showRefused(String current) {
        box.refuse(current);
    }

    @Override
    public Optional<CommitBox> valueBox() {
        return Optional.of(box);
    }
}
