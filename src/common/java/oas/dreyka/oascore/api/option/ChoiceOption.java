package oas.dreyka.oascore.api.option;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import oas.dreyka.oascore.config.Slot;

/** A setting that takes one value of an enum, written in lowercase. */
public final class ChoiceOption<E extends Enum<E>> extends Option<E> {
    private final List<E> choices;

    public ChoiceOption(String key, E defaultValue, Slot<E> slot) {
        super(key, defaultValue, slot);
        this.choices = List.of(defaultValue.getDeclaringClass().getEnumConstants());
    }

    public E get() {
        return value();
    }

    public List<E> choices() {
        return choices;
    }

    public List<String> names() {
        return choices.stream().map(this::format).toList();
    }

    @Override
    public ChoiceOption<E> renamedFrom(String formerKey) {
        addFormerKey(formerKey);
        return this;
    }

    @Override
    public Parsed<E> parse(String text) {
        String name = text.strip().toLowerCase(Locale.ROOT);
        return choices.stream()
            .filter(choice -> format(choice).equals(name))
            .findFirst()
            .map(Parsed::accepted)
            .orElseGet(() -> Parsed.refused(Refusal.of(Refusal.Reason.UNKNOWN_CHOICE)));
    }

    @Override
    public String format(E value) {
        return value.name().toLowerCase(Locale.ROOT);
    }

    @Override
    public Optional<Refusal> check(E value) {
        return Optional.empty();
    }

    @Override
    public E clamp(E value) {
        return value;
    }

    @Override
    public JsonElement toJson(E value) {
        return new JsonPrimitive(format(value));
    }

    @Override
    public Optional<E> fromJson(JsonElement element) {
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
            return Optional.empty();
        }
        Parsed<E> parsed = parse(element.getAsString());
        return parsed.isAccepted() ? Optional.of(parsed.value()) : Optional.empty();
    }
}
