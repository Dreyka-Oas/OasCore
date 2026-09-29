package oas.dreyka.oascore.api;

import java.util.Objects;
import java.util.regex.Pattern;
import oas.dreyka.oascore.api.option.BoolOption;
import oas.dreyka.oascore.api.option.ChoiceOption;
import oas.dreyka.oascore.api.option.DoubleOption;
import oas.dreyka.oascore.api.option.IntOption;
import oas.dreyka.oascore.api.option.Option;
import oas.dreyka.oascore.api.option.TextOption;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.Slot;

public final class OptionGroup {
    private static final Pattern CAMEL_CASE = Pattern.compile("[a-z][a-zA-Z0-9]*");

    private final String category;
    private final Side side;
    private final ModSettings settings;

    OptionGroup(String category, Side side, ModSettings settings) {
        requireCamelCase("category", category, "general");
        this.category = category;
        this.side = side;
        this.settings = settings;
    }

    public BoolOption bool(String key, boolean defaultValue) {
        Slot<Boolean> slot = new Slot<>(defaultValue);
        return add(new BoolOption(key, defaultValue, slot), slot);
    }

    public IntOption integer(String key, int defaultValue) {
        return integer(key, defaultValue, Integer.MIN_VALUE, Integer.MAX_VALUE);
    }

    public IntOption integer(String key, int defaultValue, int min, int max) {
        Slot<Integer> slot = new Slot<>(defaultValue);
        return add(new IntOption(key, defaultValue, min, max, slot), slot);
    }

    public DoubleOption decimal(String key, double defaultValue) {
        return decimal(key, defaultValue, -Double.MAX_VALUE, Double.MAX_VALUE);
    }

    public DoubleOption decimal(String key, double defaultValue, double min, double max) {
        Slot<Double> slot = new Slot<>(defaultValue);
        return add(new DoubleOption(key, defaultValue, min, max, slot), slot);
    }

    public TextOption text(String key, String defaultValue, int maxLength) {
        Slot<String> slot = new Slot<>(requireDefault(key, defaultValue));
        return add(new TextOption(key, defaultValue, maxLength, slot), slot);
    }

    public <E extends Enum<E>> ChoiceOption<E> choice(String key, E defaultValue) {
        Slot<E> slot = new Slot<>(requireDefault(key, defaultValue));
        return add(new ChoiceOption<>(key, defaultValue, slot), slot);
    }

    private <T> T requireDefault(String key, T defaultValue) {
        requireCamelCase("option key", key, "sleepDistance");
        return Objects.requireNonNull(defaultValue, () -> settings.modId() + " declares " + key + " with a null defaultValue");
    }

    private static void requireCamelCase(String what, String name, String example) {
        if (!CAMEL_CASE.matcher(name).matches()) {
            throw new IllegalArgumentException(what + " " + name + " must be camelCase, like " + example);
        }
    }

    private <T, O extends Option<T>> O add(O option, Slot<T> slot) {
        settings.add(category, side, option, slot);
        return option;
    }
}
