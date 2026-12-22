package oas.dreyka.oascore.api.option.list;

import com.google.gson.JsonElement;
import java.util.Optional;
import oas.dreyka.oascore.api.option.Option;
import oas.dreyka.oascore.api.option.Option.Parsed;
import oas.dreyka.oascore.api.option.Refusal;

/** How one kind of list entry is read, checked and written. */
public sealed interface ListEntries<E> permits TextEntries, IdEntries, IntegerEntries, DecimalEntries {
    Parsed<E> fromJson(JsonElement element);

    Parsed<E> parse(String text);

    Optional<Refusal> check(E entry);

    JsonElement toJson(E entry);

    default String normalise(String text) {
        return text.strip();
    }

    default Option.Range range() {
        return new Option.Range("", "");
    }

    default String text(E entry) {
        return toJson(entry).getAsString();
    }
}
