package oas.dreyka.oascore.config;

import java.util.function.BooleanSupplier;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.api.option.Option;
import oas.dreyka.oascore.api.option.Option.Parsed;
import oas.dreyka.oascore.api.option.Refusal;

/** An option with its category, its side and the place its value is kept. */
public record Setting<T>(String category, Side side, Option<T> option, Slot<T> slot) {
    public String key() {
        return option.key();
    }

    public String currentText() {
        return option.format(slot.current());
    }

    public String currentText(String part) {
        return option.formatPart(slot.current(), part);
    }

    public EditOutcome submit(String part, String text, BooleanSupplier fileUpToDate, Save save) {
        Parsed<T> parsed = option.acceptPart(slot.local(), part, text);
        if (!parsed.isAccepted()) {
            return EditOutcome.refused(currentText(part), parsed.refusal());
        }
        boolean changed = store(parsed.value());
        if (!changed && fileUpToDate.getAsBoolean()) {
            return EditOutcome.accepted(currentText(part));
        }
        if (!save.write(changed) && changed) {
            return EditOutcome.refused(currentText(part), Refusal.of(Refusal.Reason.NOT_SAVED));
        }
        return EditOutcome.accepted(currentText(part));
    }

    public boolean store(T value) {
        if (value.equals(slot.local())) {
            return false;
        }
        T before = slot.current();
        slot.setLocal(value);
        if (!before.equals(slot.current())) {
            slot.notifyListeners();
        }
        return true;
    }

    @FunctionalInterface
    public interface Save {
        boolean write(boolean changed);
    }
}
