package oas.dreyka.oascore.api.option.list.values;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import oas.dreyka.oascore.api.option.ListOption;
import oas.dreyka.oascore.api.option.Option.Parsed;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.api.option.list.ListEntries;

public final class ListValues<E> {
    private final ListEntries<E> entries;
    private final int maxEntries;
    private final int longestSendable;

    public ListValues(String key, ListEntries<E> entries, int maxEntries, int longestSendable) {
        if (maxEntries < 1 || maxEntries > ListOption.MOST_ENTRIES) {
            throw new IllegalArgumentException(key + ": " + maxEntries + " entries at most is outside 1 to " + ListOption.MOST_ENTRIES);
        }
        this.entries = entries;
        this.maxEntries = maxEntries;
        this.longestSendable = longestSendable;
    }

    public static List<String> normalised(ListEntries<String> entries, List<String> texts) {
        return texts.stream().map(entries::normalise).toList();
    }

    public Optional<Refusal> checkEntry(String text) {
        Parsed<E> parsed = entries.parse(text);
        return parsed.isAccepted() ? entries.check(parsed.value()) : Optional.of(parsed.refusal());
    }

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
            Parsed<E> entry = entries.fromJson(item);
            if (!entry.isAccepted()) {
                return Parsed.refused(entry.refusal());
            }
            read.add(entry.value());
        }
        return Parsed.accepted(List.copyOf(read));
    }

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
        boolean tooLong = toJson(value).toString().length() > longestSendable;
        return tooLong ? Optional.of(Refusal.of(Refusal.Reason.TOO_LONG, String.valueOf(longestSendable))) : Optional.empty();
    }

    public List<E> clamp(List<E> value) {
        List<E> kept = new ArrayList<>();
        int length = "[]".length();
        for (E entry : value) {
            if (kept.size() == maxEntries) {
                break;
            }
            int added = entries.toJson(entry).toString().length() + (kept.isEmpty() ? 0 : ",".length());
            boolean fits = length + added <= longestSendable;
            if (entries.check(entry).isEmpty() && !kept.contains(entry) && fits) {
                kept.add(entry);
                length += added;
            }
        }
        return List.copyOf(kept);
    }

    public JsonElement toJson(List<E> value) {
        JsonArray array = new JsonArray();
        value.forEach(entry -> array.add(entries.toJson(entry)));
        return array;
    }

    public Optional<List<E>> fromJson(JsonElement element) {
        if (!element.isJsonArray()) {
            return Optional.empty();
        }
        List<E> read = new ArrayList<>();
        Set<E> seen = new HashSet<>();
        for (JsonElement item : element.getAsJsonArray()) {
            Parsed<E> entry = entries.fromJson(item);
            if (entry.isAccepted() && seen.add(entry.value())) {
                read.add(entry.value());
            }
        }
        return Optional.of(List.copyOf(read));
    }
}
