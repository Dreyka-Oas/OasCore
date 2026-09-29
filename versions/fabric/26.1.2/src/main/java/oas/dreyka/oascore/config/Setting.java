package oas.dreyka.oascore.config;

import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.api.option.Option;
import oas.dreyka.oascore.api.option.Parsed;

public record Setting<T>(String category, Side side, Option<T> option, Slot<T> slot) {
    public String key() {
        return option.key();
    }

    public String currentText() {
        return option.format(slot.current());
    }

    public EditOutcome submit(String text) {
        Parsed<T> parsed = option.accept(text);
        if (!parsed.isAccepted()) {
            return EditOutcome.refused(currentText(), parsed.refusal());
        }
        store(parsed.value());
        return EditOutcome.accepted(currentText());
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
}
