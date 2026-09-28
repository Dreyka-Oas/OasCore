package oas.dreyka.oascore.config;

import java.util.Optional;
import oas.dreyka.oascore.api.option.Refusal;

public record EditOutcome(String currentText, Optional<Refusal> refusal) {
    public static EditOutcome accepted(String currentText) {
        return new EditOutcome(currentText, Optional.empty());
    }

    public static EditOutcome refused(String currentText, Refusal refusal) {
        return new EditOutcome(currentText, Optional.of(refusal));
    }

    public boolean isAccepted() {
        return refusal.isEmpty();
    }
}
