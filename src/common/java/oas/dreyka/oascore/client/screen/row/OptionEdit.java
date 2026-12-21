package oas.dreyka.oascore.client.screen.row;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import oas.dreyka.oascore.client.screen.RowHost;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.config.EditOutcome;
import oas.dreyka.oascore.config.sync.payload.schema.OptionSchema;

/** The value of one row: sent when the player edits it, kept once the server answers. */
final class OptionEdit {
    private final OptionRow row;
    private final RowHost host;
    private final String modId;
    private final ResetButton reset;
    private OptionSchema option;

    OptionEdit(OptionRow row, RowHost host, String modId, OptionSchema option) {
        this.row = row;
        this.host = host;
        this.modId = modId;
        this.option = option;
        this.reset = new ResetButton(modId, option, () -> this.option, () -> submit(this.option.defaultText(), () -> { }));
    }

    OptionSchema option() {
        return option;
    }

    ResetButton reset() {
        return reset;
    }

    void submit(String text, Runnable settled) {
        AtomicBoolean answered = new AtomicBoolean();
        try {
            host.model().editorFor(option).submit(modId, option.key(), text, outcome -> {
                answered.set(true);
                settled.run();
                host.liveRow(row).edit.receive(outcome);
            });
        } catch (IllegalStateException notConnected) {
            if (answered.get()) {
                throw notConnected;
            }
            settled.run();
            showNotSent();
        }
    }

    private void showNotSent() {
        row.showRefused(option.currentText(), Optional.empty());
        host.showRefusal(ScreenTexts.notSent(host.model().modName(modId), ScreenTexts.optionName(modId, option)));
    }

    private void receive(EditOutcome outcome) {
        if (!outcome.sent()) {
            showNotSent();
            return;
        }
        if (outcome.isAccepted() || !outcome.currentText().isEmpty()) {
            option = option.withCurrent(outcome.currentText());
            host.model().updateCurrent(modId, option, outcome.currentText());
            reset.update(row, option);
        }
        if (outcome.isAccepted()) {
            row.showValue(outcome.currentText());
            host.valueChanged();
            host.clearRefusal();
            return;
        }
        row.showRefused(option.currentText(), outcome.refusal());
        outcome.refusal().ifPresent(refusal -> host.showRefusal(
            ScreenTexts.refusal(host.model().modName(modId), ScreenTexts.optionName(modId, option), refusal)));
    }
}
