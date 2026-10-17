package oas.dreyka.oascore.config;

import java.util.Optional;
import oas.dreyka.oascore.api.option.Refusal;

public record EditOutcome(String currentText, Optional<Refusal> refusal, boolean sent) {
    public static final EditOutcome NOT_SENT = new EditOutcome("", Optional.empty(), false);

    public static EditOutcome accepted(String currentText) {
        return new EditOutcome(currentText, Optional.empty(), true);
    }

    public static EditOutcome refused(String currentText, Refusal refusal) {
        return new EditOutcome(currentText, Optional.of(refusal), true);
    }

    public boolean isAccepted() {
        return sent && refusal.isEmpty();
    }
}
