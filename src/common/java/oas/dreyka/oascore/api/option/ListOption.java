package oas.dreyka.oascore.api.option;

import com.google.gson.JsonElement;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import oas.dreyka.oascore.api.option.list.DecimalEntries;
import oas.dreyka.oascore.api.option.list.IdEntries;
import oas.dreyka.oascore.api.option.list.IdKind;
import oas.dreyka.oascore.api.option.list.IntegerEntries;
import oas.dreyka.oascore.api.option.list.ListEntries;
import oas.dreyka.oascore.api.option.list.ListFlavour;
import oas.dreyka.oascore.api.option.list.TextEntries;
import oas.dreyka.oascore.api.option.list.values.ListValues;
import oas.dreyka.oascore.config.Slot;

/** A setting that holds a list of texts, numbers or ids, up to a set number of entries. */
public final class ListOption<E> extends Option<List<E>> {
    public static final int DEFAULT_MAX_ENTRIES = 64;
    public static final int MOST_ENTRIES = 256;
    public static final int LONGEST_ENTRY = 256;

    private final ListFlavour flavour;
    private final IdKind idKind;
    private final int maxEntries;
    private final int maxLength;
    private final ListEntries<E> entries;
    private final ListValues<E> values;

    private ListOption(String key, List<E> defaultValue, ListFlavour flavour, IdKind idKind, int maxEntries, int maxLength,
            ListEntries<E> entries, Slot<List<E>> slot) {
        super(key, List.copyOf(defaultValue), slot);
        this.flavour = flavour;
        this.idKind = idKind;
        this.maxEntries = maxEntries;
        this.maxLength = maxLength;
        this.entries = entries;
        this.values = new ListValues<>(key, entries, maxEntries, TextOption.LONGEST_SENDABLE);
        check(defaultValue()).ifPresent(refusal -> {
            throw new IllegalArgumentException(key + ": default " + format(defaultValue()) + " is refused, " + refusal.reason());
        });
    }

    public static ListOption<String> texts(String key, List<String> defaultValue, int maxLength, int maxEntries, Slot<List<String>> slot) {
        if (maxLength < 1 || maxLength > LONGEST_ENTRY) {
            throw new IllegalArgumentException(key + ": entry length " + maxLength + " is outside 1 to " + LONGEST_ENTRY);
        }
        TextEntries entries = new TextEntries(maxLength);
        return new ListOption<>(key, ListValues.normalised(entries, defaultValue), ListFlavour.TEXT, null, maxEntries, maxLength, entries, slot);
    }

    public static ListOption<Integer> integers(String key, List<Integer> defaultValue, int min, int max, int maxEntries,
            Slot<List<Integer>> slot) {
        if (min > max) {
            throw new IllegalArgumentException(key + ": minimum " + min + " is above maximum " + max);
        }
        return new ListOption<>(key, defaultValue, ListFlavour.INTEGER, null, maxEntries, 0, new IntegerEntries(min, max), slot);
    }

    public static ListOption<Double> decimals(String key, List<Double> defaultValue, double min, double max, int maxEntries,
            Slot<List<Double>> slot) {
        if (!Double.isFinite(min) || !Double.isFinite(max) || min > max) {
            throw new IllegalArgumentException(key + " needs finite bounds, with the minimum below the maximum");
        }
        return new ListOption<>(key, defaultValue, ListFlavour.DECIMAL, null, maxEntries, 0, new DecimalEntries(min, max), slot);
    }

    public static ListOption<String> ids(String key, IdKind kind, List<String> defaultValue, int maxEntries, Slot<List<String>> slot) {
        Objects.requireNonNull(kind, key + " needs an id kind");
        IdEntries entries = new IdEntries(LONGEST_ENTRY);
        return new ListOption<>(key, ListValues.normalised(entries, defaultValue), ListFlavour.ID, kind, maxEntries, LONGEST_ENTRY, entries, slot);
    }

    public List<E> get() {
        return value();
    }

    public ListFlavour flavour() {
        return flavour;
    }

    public Optional<IdKind> idKind() {
        return Optional.ofNullable(idKind);
    }

    public int maxEntries() {
        return maxEntries;
    }

    public int maxLength() {
        return maxLength;
    }

    public Range entryRange() {
        return entries.range();
    }

    public String normaliseEntry(String text) {
        return entries.normalise(text);
    }

    public Optional<Refusal> checkEntry(String text) {
        return values.checkEntry(text);
    }

    @Override
    public ListOption<E> renamedFrom(String formerKey) {
        addFormerKey(formerKey);
        return this;
    }

    public ListOption<E> renamedFrom(String... formerKeys) {
        for (String formerKey : formerKeys) {
            addFormerKey(formerKey);
        }
        return this;
    }

    @Override
    public Parsed<List<E>> parse(String text) {
        return values.parse(text);
    }

    @Override
    public String format(List<E> value) {
        return toJson(value).toString();
    }

    @Override
    public Optional<Refusal> check(List<E> value) {
        return values.check(value);
    }

    @Override
    public List<E> clamp(List<E> value) {
        return values.clamp(value);
    }

    @Override
    public JsonElement toJson(List<E> value) {
        return values.toJson(value);
    }

    @Override
    public Optional<List<E>> fromJson(JsonElement element) {
        return values.fromJson(element);
    }
}
