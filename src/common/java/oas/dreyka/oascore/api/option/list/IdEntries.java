package oas.dreyka.oascore.api.option.list;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;
import oas.dreyka.oascore.api.option.Option.Parsed;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.config.InputForms;

public record IdEntries(int maxLength) implements ListEntries<String> {
    private static final Pattern ID = Pattern.compile("[a-z0-9_.-]+:[a-z0-9_./-]+");
    public static final String DEFAULT_NAMESPACE = "minecraft:";

    @Override
    public String normalise(String text) {
        String id = text.strip().toLowerCase(Locale.ROOT);
        return id.contains(":") ? id : DEFAULT_NAMESPACE + id;
    }

    @Override
    public Parsed<String> fromJson(JsonElement element) {
        return EntryJson.readText(this, element);
    }

    @Override
    public Parsed<String> parse(String text) {
        return Parsed.accepted(text);
    }

    @Override
    public Optional<Refusal> check(String entry) {
        if (!ID.matcher(entry).matches()) {
            return Optional.of(Refusal.of(Refusal.Reason.BAD_ID));
        }
        boolean tooLong = InputForms.length(entry) > maxLength;
        return tooLong ? Optional.of(Refusal.of(Refusal.Reason.TOO_LONG, String.valueOf(maxLength))) : Optional.empty();
    }

    @Override
    public JsonElement toJson(String entry) {
        return new JsonPrimitive(entry);
    }
}
