package oas.dreyka.oascore.api.option.list;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.Optional;
import oas.dreyka.oascore.api.option.Option;
import oas.dreyka.oascore.api.option.Option.Parsed;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.config.InputForms;

/** The whole number entries of a list, kept between two bounds. */
public record IntegerEntries(int min, int max) implements ListEntries<Integer> {
    @Override
    public Parsed<Integer> fromJson(JsonElement element) {
        return EntryJson.isNumber(element) ? parse(element.getAsString()) : Parsed.refused(Refusal.of(Refusal.Reason.NOT_A_LIST));
    }

    @Override
    public Parsed<Integer> parse(String text) {
        return InputForms.parseInt(text, this::outOfBounds);
    }

    private Refusal outOfBounds() {
        return Refusal.of(Refusal.Reason.OUT_OF_BOUNDS, String.valueOf(min), String.valueOf(max));
    }

    @Override
    public Optional<Refusal> check(Integer entry) {
        boolean outside = entry < min || entry > max;
        return outside ? Optional.of(outOfBounds()) : Optional.empty();
    }

    @Override
    public JsonElement toJson(Integer entry) {
        return new JsonPrimitive(entry);
    }

    @Override
    public Option.Range range() {
        return new Option.Range(String.valueOf(min), String.valueOf(max));
    }
}
