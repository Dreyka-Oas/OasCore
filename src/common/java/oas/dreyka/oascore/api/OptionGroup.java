package oas.dreyka.oascore.api;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import oas.dreyka.oascore.api.option.BoolOption;
import oas.dreyka.oascore.api.option.ChoiceOption;
import oas.dreyka.oascore.api.option.DoubleOption;
import oas.dreyka.oascore.api.option.FlagLine;
import oas.dreyka.oascore.api.option.FlagsOption;
import oas.dreyka.oascore.api.option.IntOption;
import oas.dreyka.oascore.api.option.ListOption;
import oas.dreyka.oascore.api.option.Option;
import oas.dreyka.oascore.api.option.TextOption;
import oas.dreyka.oascore.api.option.list.IdKind;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.Slot;

/** One category of settings. Each method declares one option in it. */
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
        return decimal(key, defaultValue, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY);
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

    public ListOption<String> textList(String key, List<String> defaultValue, int maxLength) {
        return textList(key, defaultValue, maxLength, ListOption.DEFAULT_MAX_ENTRIES);
    }

    public ListOption<String> textList(String key, List<String> defaultValue, int maxLength, int maxEntries) {
        Slot<List<String>> slot = listSlot(key, defaultValue);
        return addList(ListOption.texts(key, defaultValue, maxLength, maxEntries, slot), slot);
    }

    public ListOption<Integer> integerList(String key, List<Integer> defaultValue, int min, int max) {
        return integerList(key, defaultValue, min, max, ListOption.DEFAULT_MAX_ENTRIES);
    }

    public ListOption<Integer> integerList(String key, List<Integer> defaultValue, int min, int max, int maxEntries) {
        Slot<List<Integer>> slot = listSlot(key, defaultValue);
        return addList(ListOption.integers(key, defaultValue, min, max, maxEntries, slot), slot);
    }

    public ListOption<Double> decimalList(String key, List<Double> defaultValue, double min, double max) {
        return decimalList(key, defaultValue, min, max, ListOption.DEFAULT_MAX_ENTRIES);
    }

    public ListOption<Double> decimalList(String key, List<Double> defaultValue, double min, double max, int maxEntries) {
        Slot<List<Double>> slot = listSlot(key, defaultValue);
        return addList(ListOption.decimals(key, defaultValue, min, max, maxEntries, slot), slot);
    }

    public ListOption<String> idList(String key, IdKind kind, List<String> defaultValue) {
        return idList(key, kind, defaultValue, ListOption.DEFAULT_MAX_ENTRIES);
    }

    public ListOption<String> idList(String key, IdKind kind, List<String> defaultValue, int maxEntries) {
        Slot<List<String>> slot = listSlot(key, defaultValue);
        return addList(ListOption.ids(key, Objects.requireNonNull(kind), defaultValue, maxEntries, slot), slot);
    }

    /**
     * @param groups the lines that are not ids, parents first
     * @param ids one line per id, asked again each time the screen opens: registries are still filling when a mod starts
     */
    public <E extends Enum<E>> FlagsOption<E> flags(String key, Class<E> flags, List<FlagLine> groups, Supplier<List<FlagLine>> ids) {
        Slot<Map<String, Set<E>>> slot = new Slot<>(Map.of());
        return add(new FlagsOption<>(key, flags, groups, ids, slot), slot);
    }

    private <E> Slot<List<E>> listSlot(String key, List<E> defaultValue) {
        return new Slot<>(List.copyOf(requireDefault(key, defaultValue)));
    }

    private <E> ListOption<E> addList(ListOption<E> option, Slot<List<E>> slot) {
        slot.setLocal(option.defaultValue());
        return add(option, slot);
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
