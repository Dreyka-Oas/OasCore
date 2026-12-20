package oas.dreyka.oascore.client.screen.row;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.RowHost;
import oas.dreyka.oascore.client.screen.model.ScreenModel;
import oas.dreyka.oascore.client.screen.widget.popup.Popup;

final class TestHost implements RowHost {
    private static final Font FONT = TestFont.fixedWidth();

    private final ScreenModel model;
    Optional<Component> refusal = Optional.empty();
    Optional<Popup> popup = Optional.empty();
    final List<OptionRow> shown = new ArrayList<>();

    TestHost(ScreenModel model) {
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
