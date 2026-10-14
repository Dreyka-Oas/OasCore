package oas.dreyka.oascore.api.option;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.regex.Pattern;
import oas.dreyka.oascore.config.Slot;

public final class DoubleOption extends Option<Double> {
    private static final Pattern PLAIN_DECIMAL = Pattern.compile("[+-]?(?:[0-9]+\\.?[0-9]*|\\.[0-9]+)(?:[eE][+-]?[0-9]+)?");

    private final double min;
    private final double max;

    public DoubleOption(String key, double defaultValue, double min, double max, Slot<Double> slot) {
        super(key, defaultValue, slot);
        if (!Double.isFinite(defaultValue) || Double.isNaN(min) || Double.isNaN(max) || min > max) {
            throw new IllegalArgumentException(key + " needs a finite default and two bounds, with the minimum below the maximum; an infinite bound leaves that side open");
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
        boolean bounded = !open(min) || !open(max);
        return bounded ? Optional.of(new Range(side(min), side(max))) : Optional.empty();
    }

    @Override
    public DoubleOption renamedFrom(String formerKey) {
        addFormerKey(formerKey);
        return this;
    }

    @Override
    public Parsed<Double> parse(String text) {
        String plain = text.strip().replace(',', '.');
        double number = PLAIN_DECIMAL.matcher(plain).matches() ? Double.parseDouble(plain) : Double.NaN;
        return Double.isFinite(number) ? Parsed.accepted(number) : Parsed.refused(Refusal.of(Refusal.Reason.NOT_A_NUMBER));
    }

    @Override
    public String format(Double value) {
        return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
    }

    @Override
    public Optional<Refusal> check(Double value) {
        if (value >= min && value <= max) {
            return Optional.empty();
        }
        if (open(min)) {
            return Optional.of(Refusal.of(Refusal.Reason.ABOVE_MAXIMUM, format(max)));
        }
        if (open(max)) {
            return Optional.of(Refusal.of(Refusal.Reason.BELOW_MINIMUM, format(min)));
        }
        return Optional.of(Refusal.of(Refusal.Reason.OUT_OF_BOUNDS, format(min), format(max)));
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

    private static boolean open(double bound) {
        return Double.isInfinite(bound) || Math.abs(bound) == Double.MAX_VALUE;
    }

    private String side(double bound) {
        return open(bound) ? "" : format(bound);
    }
}
