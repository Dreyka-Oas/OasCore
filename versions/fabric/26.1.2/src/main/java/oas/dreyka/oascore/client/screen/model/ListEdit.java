package oas.dreyka.oascore.client.screen.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.google.gson.internal.LazilyParsedNumber;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.function.ToIntFunction;
import oas.dreyka.oascore.api.option.IdKind;
import oas.dreyka.oascore.api.option.ListFlavour;
import oas.dreyka.oascore.api.option.ListOption;
import oas.dreyka.oascore.api.option.Parsed;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.config.Slot;
import oas.dreyka.oascore.config.sync.payload.OptionSchema;

/** Adds and removes entries of a list setting the way the game will check them, before the list is sent. */
public final class ListEdit {
    private static final String DEFAULT_NAMESPACE = "minecraft:";

    private final ListOption<?> option;

    private ListEdit(ListOption<?> option) {
        this.option = option;
    }

    /** Empty when the shape the server sent is one no list could be declared with. */
    public static Optional<ListEdit> of(OptionSchema schema) {
        if (schema.kind() != OptionSchema.Kind.LIST || schema.listFlavour().isEmpty()) {
            return Optional.empty();
        }
        try {
            return Optional.of(new ListEdit(option(schema, schema.listFlavour().get())));
        } catch (IllegalArgumentException | NoSuchElementException unusable) {
            return Optional.empty();
        }
    }

    private static ListOption<?> option(OptionSchema schema, ListFlavour flavour) {
        String key = schema.key();
        int most = schema.maxEntries();
        return switch (flavour) {
            case TEXT -> ListOption.texts(key, List.of(), schema.maxLength(), most, new Slot<>(List.of()));
            case ID -> ListOption.ids(key, schema.idKind().orElseThrow(), List.of(), most, new Slot<>(List.of()));
            case INTEGER -> ListOption.integers(key, List.of(), whole(schema.min(), Integer.MIN_VALUE),
                whole(schema.max(), Integer.MAX_VALUE), most, new Slot<>(List.of()));
            case DECIMAL -> ListOption.decimals(key, List.of(), number(schema.min(), -Double.MAX_VALUE),
                number(schema.max(), Double.MAX_VALUE), most, new Slot<>(List.of()));
        };
    }

    private static int whole(String text, int fallback) {
        return text.isEmpty() ? fallback : Integer.parseInt(text);
    }

    private static double number(String text, double fallback) {
        return text.isEmpty() ? fallback : Double.parseDouble(text);
    }

    public Optional<IdKind> idKind() {
        return option.idKind();
    }

    public int maxEntries() {
        return option.maxEntries();
    }

    public boolean isFull(List<String> entries) {
        return entries.size() >= option.maxEntries();
    }

    /** The whole list as it would be sent with the typed entry at its end, or why it would be refused. */
    public Parsed<String> add(List<String> entries, String typed) {
        String entry = option.normaliseEntry(typed);
        Optional<Refusal> refused = option.checkEntry(entry);
        if (refused.isPresent()) {
            return Parsed.refused(refused.get());
        }
        List<String> grown = new ArrayList<>(entries);
        grown.add(canonical(entry));
        return checked(option, json(grown));
    }

    private static <E> Parsed<String> checked(ListOption<E> option, String json) {
        Parsed<List<E>> parsed = option.parse(json);
        if (!parsed.isAccepted()) {
            return Parsed.refused(parsed.refusal());
        }
        Optional<Refusal> refused = option.check(parsed.value());
        return refused.isPresent() ? Parsed.refused(refused.get()) : Parsed.accepted(option.format(parsed.value()));
    }

    public String remove(List<String> entries, int index) {
        List<String> kept = new ArrayList<>(entries);
        kept.remove(index);
        return json(kept);
    }

    private String canonical(String entry) {
        return switch (option.flavour()) {
            case INTEGER -> String.valueOf(Integer.parseInt(entry.strip()));
            case DECIMAL -> BigDecimal.valueOf(Double.parseDouble(entry.strip().replace(',', '.'))).stripTrailingZeros()
                .toPlainString();
            case TEXT, ID -> entry;
        };
    }

    private String json(List<String> entries) {
        boolean numbers = option.flavour() == ListFlavour.INTEGER || option.flavour() == ListFlavour.DECIMAL;
        JsonArray array = new JsonArray();
        entries.forEach(entry -> array.add(numbers ? new JsonPrimitive(new LazilyParsedNumber(entry)) : new JsonPrimitive(entry)));
        return array.toString();
    }

    /** The entries of a list's text form, numbers as written; nothing when the text is not a list. */
    public static List<String> entries(String text) {
        try {
            JsonElement element = JsonParser.parseString(text);
            if (!element.isJsonArray()) {
                return List.of();
            }
            List<String> entries = new ArrayList<>();
            element.getAsJsonArray().forEach(entry -> entries.add(entry.isJsonPrimitive() ? entry.getAsString() : entry.toString()));
            return List.copyOf(entries);
        } catch (JsonParseException e) {
            return List.of();
        }
    }

    public static String shortName(String entry) {
        return entry.startsWith(DEFAULT_NAMESPACE) ? entry.substring(DEFAULT_NAMESPACE.length()) : entry;
    }

    /** As many short names as fit in the width, then how many more there are; always at least the first. */
    public static String summary(List<String> entries, int width, ToIntFunction<String> widthOf) {
        String shown = "";
        for (int count = entries.size(); count >= 1; count--) {
            shown = String.join(", ", entries.subList(0, count).stream().map(ListEdit::shortName).toList())
                + (count < entries.size() ? " +" + (entries.size() - count) : "");
            if (widthOf.applyAsInt(shown) <= width) {
                return shown;
            }
        }
        return shown;
    }
}
