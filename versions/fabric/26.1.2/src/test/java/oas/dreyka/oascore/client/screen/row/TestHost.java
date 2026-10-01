package oas.dreyka.oascore.client.screen.row;

import java.util.Optional;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.RowHost;
import oas.dreyka.oascore.client.screen.model.ScreenModel;
import oas.dreyka.oascore.client.screen.widget.ChoicePopup;

final class TestHost implements RowHost {
    private final ScreenModel model;
    Optional<Component> refusal = Optional.empty();
    Optional<ChoicePopup> popup = Optional.empty();

    TestHost(ScreenModel model) {
        this.model = model;
    }

    @Override
    public ScreenModel model() {
        return model;
    }

    @Override
    public Font getFont() {
        return null;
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
    public void openPopup(ChoicePopup popup) {
        this.popup = Optional.of(popup);
    }
}
