package oas.dreyka.oascore.api.option.list;

import com.google.gson.JsonElement;
import oas.dreyka.oascore.api.option.Option.Parsed;
import oas.dreyka.oascore.api.option.Refusal;

/** JSON reading shared by the kinds of list entries. */
final class EntryJson {
    private EntryJson() {
    }

    static boolean isNumber(JsonElement element) {
        return element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber();
    }

    static Parsed<String> readText(ListEntries<String> entries, JsonElement element) {
        boolean text = element.isJsonPrimitive() && element.getAsJsonPrimitive().isString();
        return text ? Parsed.accepted(entries.normalise(element.getAsString())) : Parsed.refused(Refusal.of(Refusal.Reason.NOT_A_LIST));
    }
}
