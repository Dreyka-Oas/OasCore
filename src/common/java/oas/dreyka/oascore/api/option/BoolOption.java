package oas.dreyka.oascore.api.option;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.Optional;
import oas.dreyka.oascore.config.Slot;

/** An on or off setting. */
public final class BoolOption extends Option<Boolean> {
    public BoolOption(String key, boolean defaultValue, Slot<Boolean> slot) {
        super(key, defaultValue, slot);
    }

    public boolean get() {
        return value();
    }

    @Override
    public BoolOption renamedFrom(String formerKey) {
        addFormerKey(formerKey);
        return this;
    }

    @Override
    public Parsed<Boolean> parse(String text) {
        String cleaned = text.strip();
        if (cleaned.equalsIgnoreCase("true") || cleaned.equalsIgnoreCase("false")) {
            return Parsed.accepted(Boolean.parseBoolean(cleaned));
        }
        return Parsed.refused(Refusal.of(Refusal.Reason.NOT_TRUE_OR_FALSE));
    }

    @Override
    public String format(Boolean value) {
        return value.toString();
    }

    @Override
    public Optional<Refusal> check(Boolean value) {
        return Optional.empty();
    }

    @Override
    public Boolean clamp(Boolean value) {
        return value;
    }

    @Override
    public JsonElement toJson(Boolean value) {
        return new JsonPrimitive(value);
    }

    @Override
    public Optional<Boolean> fromJson(JsonElement element) {
        boolean isBoolean = element.isJsonPrimitive() && element.getAsJsonPrimitive().isBoolean();
        return isBoolean ? Optional.of(element.getAsBoolean()) : Optional.empty();
    }
}
