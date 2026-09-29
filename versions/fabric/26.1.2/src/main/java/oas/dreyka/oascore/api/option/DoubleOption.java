package oas.dreyka.oascore.api.option;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.math.BigDecimal;
import java.util.Optional;
import oas.dreyka.oascore.config.Slot;

public final class DoubleOption extends Option<Double> {
    private final double min;
    private final double max;

    public DoubleOption(String key, double defaultValue, double min, double max, Slot<Double> slot) {
        super(key, defaultValue, slot);
        if (!Double.isFinite(defaultValue) || !Double.isFinite(min) || !Double.isFinite(max) || min > max) {
            throw new IllegalArgumentException(key + " needs a finite default and finite bounds, with the minimum below the maximum; call decimal(key, defaultValue) for no bounds");
        }
        if (defaultValue < min || defaultValue > max) {
            throw new IllegalArgumentException(key + ": default " + defaultValue + " is outside " + min + " to " + max);
        }
        this.min = min;
        this.max = max;
    }

    public double get() {
        return value();
    }

    public double min() {
        return min;
    }

    public double max() {
        return max;
    }

    @Override
    public Optional<Range> range() {
        boolean bounded = min != -Double.MAX_VALUE || max != Double.MAX_VALUE;
        return bounded ? Optional.of(new Range(format(min), format(max))) : Optional.empty();
    }

    @Override
    public DoubleOption renamedFrom(String formerKey) {
        addFormerKey(formerKey);
        return this;
    }

    @Override
    public Parsed<Double> parse(String text) {
        double number;
        try {
            number = Double.parseDouble(text.strip().replace(',', '.'));
        } catch (NumberFormatException e) {
            number = Double.NaN;
        }
        return Double.isFinite(number) ? Parsed.accepted(number) : Parsed.refused(Refusal.of(Refusal.Reason.NOT_A_NUMBER));
    }

    @Override
    public String format(Double value) {
        return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
    }

    @Override
    public Optional<Refusal> check(Double value) {
        boolean outside = value < min || value > max;
        return outside ? Optional.of(Refusal.of(Refusal.Reason.OUT_OF_BOUNDS, format(min), format(max))) : Optional.empty();
    }

    @Override
    public Double clamp(Double value) {
        return Math.clamp(value, min, max);
    }

    @Override
    public JsonElement toJson(Double value) {
        return new JsonPrimitive(value);
    }

    @Override
    public Optional<Double> fromJson(JsonElement element) {
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
            return Optional.empty();
        }
        double number = element.getAsDouble();
        return Double.isFinite(number) ? Optional.of(number) : Optional.empty();
    }
}
