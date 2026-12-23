package oas.dreyka.oascore.client.screen.row.control;

import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.api.option.list.IdKind;
import oas.dreyka.oascore.client.screen.IdLookup;
import oas.dreyka.oascore.client.screen.RowHost;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.client.screen.model.list.ListEdit;
import oas.dreyka.oascore.client.screen.model.list.PendingEntries;
import oas.dreyka.oascore.client.screen.row.OptionRow;
import oas.dreyka.oascore.client.screen.widget.ChoiceButton;
import oas.dreyka.oascore.client.screen.widget.popup.ListPopup;
import oas.dreyka.oascore.client.screen.widget.popup.ListSource;
import oas.dreyka.oascore.client.screen.widget.popup.Popup;
import oas.dreyka.oascore.client.screen.widget.popup.entries.EntriesPopup;
import oas.dreyka.oascore.client.screen.widget.popup.entries.IdSuggestions;
import oas.dreyka.oascore.client.screen.widget.popup.grid.GridPopup;
import oas.dreyka.oascore.config.sync.payload.schema.OptionSchema;

/** A row with a button that opens the panel of a list. */
public final class EntriesRow extends OptionRow {
    private static final int TEXT_ROOM = 36;

    private final ListEdit edit;
    private final ChoiceButton button;
    private List<String> entries = List.of();
    private Optional<ListPopup> panel = Optional.empty();

    public EntriesRow(RowHost host, String modId, OptionSchema option) {
        super(host, modId, option);
        this.edit = ListEdit.of(option).orElseThrow();
        this.button = new ChoiceButton(CONTROL_WIDTH, () -> host.openPopup(panel()),
            () -> CommonComponents.optionNameValue(
                ScreenTexts.optionName(modId, option()), ScreenTexts.listSummary(entries)));
        showValue(option.currentText());
    }

    @Override
    public Optional<Popup> reopen(Popup previous) {
        ListPopup reopened = panel();
        reopened.keepPlace(previous);
        return Optional.of(reopened);
    }

    private ListPopup panel() {
        ListPopup opened = edit.idKind().filter(EntriesRow::picksInGrid).map(kind -> grid()).orElseGet(this::lines);
        panel = Optional.of(opened);
        return opened;
    }

    private static boolean picksInGrid(IdKind kind) {
        return kind == IdKind.ITEM || kind == IdKind.ENTITY;
    }

    private ListPopup grid() {
        return new GridPopup(source(), ScreenTexts.optionName(modId, option()), host.getFont(),
            Minecraft.getInstance().getWindow().getGuiScaledWidth());
    }

    private ListPopup lines() {
        IdSuggestions ids = edit.idKind().map(kind -> IdSuggestions.of(IdLookup.game(), kind)).orElseGet(IdSuggestions::none);
        return new EntriesPopup(source(), button, host.getFont(), ids);
    }

    private ListSource source() {
        return new ListSource(modId, key(), edit, () -> pending().shown(entries), this::send);
    }

    private void send(String json) {
        PendingEntries pending = pending();
        long request = pending.sent(json);
        submit(json, () -> pending.answered(request));
    }

    private PendingEntries pending() {
        return host.model().pending(modId, key());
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
        show(text);
        panel.ifPresent(open -> open.answered(true, Optional.empty()));
    }

    @Override
    protected void showRefused(String current, Optional<Refusal> refusal) {
        show(current);
        panel.ifPresent(open -> open.answered(false, refusal));
    }

    private void show(String text) {
        entries = ListEdit.entries(text);
        showSummary();
    }

    private void showSummary() {
        List<String> shown = pending().shown(entries);
        button.setMessage(shown.isEmpty() ? ScreenTexts.listSummary(shown)
            : Component.literal(ListEdit.summary(shown, button.getWidth() - TEXT_ROOM, host.getFont()::width)));
    }
}
