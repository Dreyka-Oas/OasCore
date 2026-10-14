package oas.dreyka.oascore.api.option;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import oas.dreyka.oascore.api.option.list.IdKind;
import oas.dreyka.oascore.api.option.list.ListEntries;
import oas.dreyka.oascore.api.option.list.ListFlavour;
import oas.dreyka.oascore.config.Slot;

public final class ListOption<E> extends Option<List<E>> {
    public static final int DEFAULT_MAX_ENTRIES = 64;
    public static final int MOST_ENTRIES = 256;
    public static final int LONGEST_ENTRY = 256;

    private final ListFlavour flavour;
    private final IdKind idKind;
    private final int maxEntries;
    private final int maxLength;
    private final ListEntries<E> entries;

    private ListOption(String key, List<E> defaultValue, ListFlavour flavour, IdKind idKind, int maxEntries, int maxLength,
            ListEntries<E> entries, Slot<List<E>> slot) {
        super(key, List.copyOf(defaultValue), slot);
        if (maxEntries < 1 || maxEntries > MOST_ENTRIES) {
            throw new IllegalArgumentException(key + ": " + maxEntries + " entries at most is outside 1 to " + MOST_ENTRIES);
        }
        this.flavour = flavour;
        this.idKind = idKind;
        this.maxEntries = maxEntries;
        this.maxLength = maxLength;
        this.entries = entries;
        check(defaultValue()).ifPresent(refusal -> {
            throw new IllegalArgumentException(key + ": default " + format(defaultValue()) + " is refused, " + refusal.reason());
        });
    }

    public static ListOption<String> texts(String key, List<String> defaultValue, int maxLength, int maxEntries, Slot<List<String>> slot) {
        if (maxLength < 1 || maxLength > LONGEST_ENTRY) {
            throw new IllegalArgumentException(key + ": entry length " + maxLength + " is outside 1 to " + LONGEST_ENTRY);
        }
        ListEntries.Texts entries = new ListEntries.Texts(maxLength);
        return new ListOption<>(key, normalised(entries, defaultValue), ListFlavour.TEXT, null, maxEntries, maxLength, entries, slot);
    }

    public static ListOption<Integer> integers(String key, List<Integer> defaultValue, int min, int max, int maxEntries,
            Slot<List<Integer>> slot) {
        if (min > max) {
            throw new IllegalArgumentException(key + ": minimum " + min + " is above maximum " + max);
        }
        return new ListOption<>(key, defaultValue, ListFlavour.INTEGER, null, maxEntries, 0, new ListEntries.Integers(min, max), slot);
    }

    public static ListOption<Double> decimals(String key, List<Double> defaultValue, double min, double max, int maxEntries,
            Slot<List<Double>> slot) {
        if (!Double.isFinite(min) || !Double.isFinite(max) || min > max) {
            throw new IllegalArgumentException(key + " needs finite bounds, with the minimum below the maximum");
        }
        return new ListOption<>(key, defaultValue, ListFlavour.DECIMAL, null, maxEntries, 0, new ListEntries.Decimals(min, max), slot);
    }

    public static ListOption<String> ids(String key, IdKind kind, List<String> defaultValue, int maxEntries, Slot<List<String>> slot) {
        Objects.requireNonNull(kind, key + " needs an id kind");
        ListEntries.Ids entries = new ListEntries.Ids(LONGEST_ENTRY);
        return new ListOption<>(key, normalised(entries, defaultValue), ListFlavour.ID, kind, maxEntries, LONGEST_ENTRY, entries, slot);
    }

    private static List<String> normalised(ListEntries<String> entries, List<String> texts) {
        return texts.stream().map(entries::normalise).toList();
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
        Parsed<E> parsed = entries.readTyped(text);
        return parsed.isAccepted() ? entries.check(parsed.value()) : Optional.of(parsed.refusal());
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
        JsonElement element;
        try {
            element = JsonParser.parseString(text);
        } catch (JsonParseException e) {
            return Parsed.refused(Refusal.of(Refusal.Reason.NOT_A_LIST));
        }
        if (!element.isJsonArray()) {
            return Parsed.refused(Refusal.of(Refusal.Reason.NOT_A_LIST));
        }
        List<E> read = new ArrayList<>();
        for (JsonElement item : element.getAsJsonArray()) {
            Parsed<E> entry = entries.read(item);
            if (!entry.isAccepted()) {
                return Parsed.refused(entry.refusal());
            }
            read.add(entry.value());
        }
        return Parsed.accepted(List.copyOf(read));
    }

    @Override
    public String format(List<E> value) {
        return toJson(value).toString();
    }

    @Override
    public Optional<Refusal> check(List<E> value) {
        if (value.size() > maxEntries) {
            return Optional.of(Refusal.of(Refusal.Reason.TOO_MANY, String.valueOf(maxEntries)));
        }
        Set<E> seen = new HashSet<>();
        for (E entry : value) {
            Optional<Refusal> refusal = entries.check(entry);
            if (refusal.isPresent()) {
                return refusal;
            }
            if (!seen.add(entry)) {
                return Optional.of(Refusal.of(Refusal.Reason.DUPLICATE, entries.text(entry)));
            }
        }
        boolean tooLong = format(value).length() > TextOption.LONGEST_SENDABLE;
        return tooLong ? Optional.of(Refusal.of(Refusal.Reason.TOO_LONG, String.valueOf(TextOption.LONGEST_SENDABLE))) : Optional.empty();
    }

    @Override
    public List<E> clamp(List<E> value) {
        List<E> kept = new ArrayList<>();
        int length = "[]".length();
        for (E entry : value) {
            if (kept.size() == maxEntries) {
                break;
            }
            int added = entries.write(entry).toString().length() + (kept.isEmpty() ? 0 : ",".length());
            boolean fits = length + added <= TextOption.LONGEST_SENDABLE;
            if (entries.check(entry).isEmpty() && !kept.contains(entry) && fits) {
                kept.add(entry);
                length += added;
            }
        }
        return List.copyOf(kept);
    }

    @Override
    public JsonElement toJson(List<E> value) {
        JsonArray array = new JsonArray();
        value.forEach(entry -> array.add(entries.write(entry)));
        return array;
    }

    @Override
    public Optional<List<E>> fromJson(JsonElement element) {
        if (!element.isJsonArray()) {
            return Optional.empty();
        }
        List<E> read = new ArrayList<>();
        Set<E> seen = new HashSet<>();
        for (JsonElement item : element.getAsJsonArray()) {
            Parsed<E> entry = entries.read(item);
            if (entry.isAccepted() && seen.add(entry.value())) {
                read.add(entry.value());
            }
        }
        return Optional.of(List.copyOf(read));
    }
}
