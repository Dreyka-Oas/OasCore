package oas.dreyka.oascore.api.option;

public record Parsed<T>(T value, Refusal refusal) {
    public static <T> Parsed<T> accepted(T value) {
        return new Parsed<>(value, null);
    }

    public static <T> Parsed<T> refused(Refusal refusal) {
        return new Parsed<>(null, refusal);
    }

    public boolean isAccepted() {
        return refusal == null;
    }
}
