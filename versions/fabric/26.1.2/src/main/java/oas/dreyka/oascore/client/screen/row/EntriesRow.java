package oas.dreyka.oascore.client.screen.row;

import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.IdLookup;
import oas.dreyka.oascore.client.screen.RowHost;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.client.screen.model.ListEdit;
import oas.dreyka.oascore.client.screen.widget.ChoiceButton;
import oas.dreyka.oascore.client.screen.widget.EntriesPopup;
import oas.dreyka.oascore.client.screen.widget.IdSuggestions;
import oas.dreyka.oascore.client.screen.widget.Popup;
import oas.dreyka.oascore.config.sync.payload.OptionSchema;

public final class EntriesRow extends OptionRow {
    // The choice button keeps room for its arrow on both sides of its text.
    private static final int TEXT_ROOM = 36;

    private final ListEdit edit;
    private final ChoiceButton button;
    private List<String> entries = List.of();

    public EntriesRow(RowHost host, String modId, OptionSchema option) {
        super(host, modId, option);
        this.edit = ListEdit.of(option).orElseThrow();
        this.button = new ChoiceButton(CONTROL_WIDTH, pressed -> host.openPopup(panel()),
            message -> AbstractWidget.wrapDefaultNarrationMessage(CommonComponents.optionNameValue(
                ScreenTexts.optionName(modId, option()), ScreenTexts.listSummary(entries))));
        showValue(option.currentText());
    }

    @Override
    public Optional<Popup> reopen(Popup previous) {
        EntriesPopup panel = panel();
        panel.keepPlace(previous);
        return Optional.of(panel);
    }

    private EntriesPopup panel() {
        IdSuggestions ids = edit.idKind().map(kind -> IdSuggestions.of(IdLookup.game(), kind)).orElseGet(IdSuggestions::none);
        return new EntriesPopup(modId, key(), button, host.getFont(), edit, () -> entries, this::submit, ids);
    }

    @Override
    protected List<AbstractWidget> controls() {
        return List.of(button);
    }

    @Override
    protected void placeControls(int x, int y, int width) {
        button.setPosition(x, y);
        if (width != button.getWidth()) {
            button.setWidth(width);
            showSummary();
        }
    }

    @Override
    protected void showValue(String text) {
        entries = ListEdit.entries(text);
        showSummary();
    }

    private void showSummary() {
        button.setMessage(entries.isEmpty() ? ScreenTexts.listSummary(entries)
            : Component.literal(ListEdit.summary(entries, button.getWidth() - TEXT_ROOM, host.getFont()::width)));
    }
}
