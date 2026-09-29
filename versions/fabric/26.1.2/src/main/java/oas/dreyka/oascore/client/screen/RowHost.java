package oas.dreyka.oascore.client.screen;

import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.model.ScreenModel;
import oas.dreyka.oascore.client.screen.widget.ChoicePopup;

public interface RowHost {
    ScreenModel model();

    void showRefusal(Component refusal);

    void clearRefusal();

    void openPopup(ChoicePopup popup);
}
