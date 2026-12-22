package oas.dreyka.oascore.api.option;

import java.util.List;
import java.util.Locale;

/** Why a value was refused, with the details its translated message shows. */
public record Refusal(Reason reason, List<String> arguments) {
    public Refusal {
        arguments = List.copyOf(arguments);
    }

    public static Refusal of(Reason reason, String... arguments) {
        return new Refusal(reason, List.of(arguments));
    }

    public String translationKey() {
        return "oascore.refusal." + reason.name().toLowerCase(Locale.ROOT);
    }

    public enum Reason {
        OUT_OF_BOUNDS,
        NOT_WHOLE_NUMBER,
        NOT_A_NUMBER,
        NOT_TRUE_OR_FALSE,
        TOO_LONG,
        UNKNOWN_CHOICE,
        UNKNOWN_OPTION,
        NOT_ALLOWED,
        NOT_SAVED,
        DUPLICATE,
        TOO_MANY,
        NOT_A_LIST,
        BAD_ID,
        TOO_FAST,
        BELOW_MINIMUM,
        ABOVE_MAXIMUM
    }
}
