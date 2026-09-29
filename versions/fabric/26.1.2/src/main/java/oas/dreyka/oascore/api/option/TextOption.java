package oas.dreyka.oascore.api.option;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.Optional;
import oas.dreyka.oascore.config.Slot;

public final class TextOption extends Option<String> {
    private static final int LONGEST_SENDABLE = 8192;

    private final int maxLength;

    public TextOption(String key, String defaultValue, int maxLength, Slot<String> slot) {
        super(key, defaultValue, slot);
        if (maxLength < 1 || defaultValue.length() > maxLength) {
            throw new IllegalArgumentException(key + ": default " + defaultValue + " does not fit in " + maxLength + " characters");
        }
        if (maxLength > LONGEST_SENDABLE) {
            throw new IllegalArgumentException(key + ": maximum length " + maxLength + " is above " + LONGEST_SENDABLE + ", the longest text a value packet carries");
        }
        this.maxLength = maxLength;
    }

    public String get() {
        return value();
    }

    public int maxLength() {
        return maxLength;
    }

    @Override
    public TextOption renamedFrom(String formerKey) {
        addFormerKey(formerKey);
        return this;
    }

    @Override
    public Parsed<String> parse(String text) {
        return Parsed.accepted(text);
    }

    @Override
    public String format(String value) {
        return value;
    }

    @Override
    public Optional<Refusal> check(String value) {
        boolean tooLong = value.length() > maxLength;
        return tooLong ? Optional.of(Refusal.of(Refusal.Reason.TOO_LONG, String.valueOf(maxLength))) : Optional.empty();
    }

    @Override
    public String clamp(String value) {
        if (value.length() <= maxLength) {
            return value;
        }
        int cut = maxLength > 0 && Character.isHighSurrogate(value.charAt(maxLength - 1)) ? maxLength - 1 : maxLength;
        return value.substring(0, cut);
    }

    @Override
    public JsonElement toJson(String value) {
        return new JsonPrimitive(value);
    }

    @Override
    public Optional<String> fromJson(JsonElement element) {
        boolean isText = element.isJsonPrimitive() && element.getAsJsonPrimitive().isString();
        return isText ? Optional.of(element.getAsString()) : Optional.empty();
    }
}
