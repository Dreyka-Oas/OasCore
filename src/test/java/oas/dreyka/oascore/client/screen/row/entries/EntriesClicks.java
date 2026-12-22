package oas.dreyka.oascore.client.screen.row.entries;

import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import oas.dreyka.oascore.api.option.list.ListFlavour;
import oas.dreyka.oascore.client.screen.row.TestHost;
import oas.dreyka.oascore.client.screen.row.control.EntriesRow;
import oas.dreyka.oascore.client.screen.widget.popup.entries.EntriesPopup;
import oas.dreyka.oascore.client.view.ViewButton;
import oas.dreyka.oascore.config.sync.payload.schema.OptionSchema;

/** Opens the list panel and clicks its crosses for the tests. */
final class EntriesClicks {
    static final OptionSchema WORDS = new OptionSchema("bannedWords", "limits", "Limits", false,
        OptionSchema.Kind.LIST, "Banned words", "", "[\"creeper\"]", "[\"creeper\",\"skeleton\",\"zombie\"]", "", "", 16,
        List.of(), List.of(), Optional.of(ListFlavour.TEXT), Optional.empty(), 8, Optional.empty());
    private static final int CROSS_INSET = 7;
    private static final int SCREEN_HEIGHT = 480;

    private EntriesClicks() {
    }

    static EntriesPopup open(TestHost host, EntriesRow row) {
        ((ViewButton) row.widgets().get(0)).press();
        EntriesPopup panel = (EntriesPopup) host.popup.orElseThrow();
        panel.fit(SCREEN_HEIGHT);
        return panel;
    }

    static void clickCross(EntriesPopup panel, int line) {
        ScreenRectangle cross = panel.line(line);
        panel.mouseClicked(cross.right() - CROSS_INSET, cross.top() + cross.height() / 2.0);
    }
}
