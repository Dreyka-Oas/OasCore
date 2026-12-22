package oas.dreyka.oascore.api.option.list;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.Optional;
import oas.dreyka.oascore.api.option.Option.Parsed;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.config.InputForms;

/** The text entries of a list, each limited in characters. */
public record TextEntries(int maxLength) implements ListEntries<String> {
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
        return InputForms.tooLong(InputForms.length(entry), maxLength);
    }

    @Override
    public JsonElement toJson(String entry) {
        return new JsonPrimitive(entry);
    }
}
