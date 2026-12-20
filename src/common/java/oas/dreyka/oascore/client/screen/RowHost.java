package oas.dreyka.oascore.client.screen;

import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.model.ScreenModel;
import oas.dreyka.oascore.client.screen.row.OptionRow;
import oas.dreyka.oascore.client.screen.widget.popup.Popup;

public interface RowHost {
    ScreenModel model();

    Font getFont();

    /** The height of an option, more when the screen is too narrow for a name and its control side by side. */
    int rowHeight();

    void showRefusal(Component refusal);

    void clearRefusal();

    void openPopup(Popup popup);

    OptionRow liveRow(OptionRow sent);
}
