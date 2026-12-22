package oas.dreyka.oascore.client.screen.row;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.RowHost;
import oas.dreyka.oascore.client.screen.model.ScreenModel;
import oas.dreyka.oascore.client.screen.widget.popup.Popup;

/** Stands in for the screen around a row. */
public final class TestHost implements RowHost {
    private static final Font FONT = TestFont.fixedWidth();

    private final ScreenModel model;
    public Optional<Component> refusal = Optional.empty();
    public Optional<Popup> popup = Optional.empty();
    public final List<OptionRow> shown = new ArrayList<>();

    public TestHost(ScreenModel model) {
        this.model = model;
    }

    @Override
    public ScreenModel model() {
        return model;
    }

    @Override
    public Font getFont() {
        return FONT;
    }

    @Override
    public int rowHeight() {
        return 24;
    }

    @Override
    public void showRefusal(Component text) {
        refusal = Optional.of(text);
    }

    @Override
    public void clearRefusal() {
        refusal = Optional.empty();
    }

    @Override
    public void openPopup(Popup popup) {
        this.popup = Optional.of(popup);
    }

    @Override
    public void valueChanged() {
        shown.forEach(OptionRow::otherValueChanged);
    }

    @Override
    public OptionRow liveRow(OptionRow sent) {
        return shown.stream()
            .filter(row -> row.modId().equals(sent.modId()) && row.key().equals(sent.key()))
            .findFirst()
            .orElse(sent);
    }
}
