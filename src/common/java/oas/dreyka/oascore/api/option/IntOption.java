package oas.dreyka.oascore.api.option;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.math.BigInteger;
import java.util.Optional;
import oas.dreyka.oascore.config.InputForms;
import oas.dreyka.oascore.config.Numbers;
import oas.dreyka.oascore.config.Slot;

public final class IntOption extends Option<Integer> {
    private static final BigInteger LOWEST = BigInteger.valueOf(Integer.MIN_VALUE);
    private static final BigInteger HIGHEST = BigInteger.valueOf(Integer.MAX_VALUE);

    private final int min;
    private final int max;

    public IntOption(String key, int defaultValue, int min, int max, Slot<Integer> slot) {
        super(key, defaultValue, slot);
        if (min > max) {
            throw new IllegalArgumentException(key + ": minimum " + min + " is above maximum " + max);
        }
        if (defaultValue < min || defaultValue > max) {
            throw new IllegalArgumentException(key + ": default " + defaultValue + " is outside " + min + " to " + max);
        }
        this.min = min;
        this.max = max;
    }

    public int get() {
        return value();
    }

    public int min() {
        return min;
    }

    public int max() {
        return max;
    }

    @Override
    public Optional<Range> range() {
        boolean bounded = min != Integer.MIN_VALUE || max != Integer.MAX_VALUE;
        return bounded ? Optional.of(new Range(side(min, Integer.MIN_VALUE), side(max, Integer.MAX_VALUE))) : Optional.empty();
    }

    @Override
    public IntOption renamedFrom(String formerKey) {
        addFormerKey(formerKey);
        return this;
    }

    @Override
    public Parsed<Integer> parse(String text) {
        Optional<BigInteger> number = InputForms.wholeNumber(text);
        if (number.isEmpty()) {
            return Parsed.refused(Refusal.of(Refusal.Reason.NOT_WHOLE_NUMBER));
        }
        if (number.get().bitLength() >= Integer.SIZE) {
            return Parsed.refused(outOfBounds());
        }
        return Parsed.accepted(number.get().intValue());
    }

    @Override
    public String format(Integer value) {
        return Integer.toString(value);
    }

    @Override
    public Optional<Refusal> check(Integer value) {
        return value < min || value > max ? Optional.of(outOfBounds()) : Optional.empty();
    }

    @Override
    public Integer clamp(Integer value) {
        return Numbers.clamp(value, min, max);
    }

    @Override
    public JsonElement toJson(Integer value) {
        return new JsonPrimitive(value);
    }

    @Override
    public Optional<Integer> fromJson(JsonElement element) {
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
            return Optional.empty();
        }
        return InputForms.wholeNumber(element.getAsString()).map(number -> number.max(LOWEST).min(HIGHEST).intValue());
    }

    private String side(int bound, int open) {
        return bound == open ? "" : format(bound);
    }

    private Refusal outOfBounds() {
        return Refusal.of(Refusal.Reason.OUT_OF_BOUNDS, format(min), format(max));
    }
}
