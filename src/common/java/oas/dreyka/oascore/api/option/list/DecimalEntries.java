package oas.dreyka.oascore.api.option.list;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.math.BigDecimal;
import java.util.Optional;
import oas.dreyka.oascore.api.option.Option;
import oas.dreyka.oascore.api.option.Option.Parsed;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.config.InputForms;

/** The decimal entries of a list, kept between two bounds. */
public record DecimalEntries(double min, double max) implements ListEntries<Double> {
    @Override
    public Parsed<Double> fromJson(JsonElement element) {
        return EntryJson.isNumber(element) ? finite(element.getAsDouble()) : Parsed.refused(Refusal.of(Refusal.Reason.NOT_A_LIST));
    }

    @Override
    public Parsed<Double> parse(String text) {
        return InputForms.parseDecimal(text);
    }

    private static Parsed<Double> finite(double number) {
        return Double.isFinite(number) ? Parsed.accepted(number) : Parsed.refused(Refusal.of(Refusal.Reason.NOT_A_NUMBER));
    }

    @Override
    public Optional<Refusal> check(Double entry) {
        boolean outside = entry < min || entry > max;
        return outside ? Optional.of(Refusal.of(Refusal.Reason.OUT_OF_BOUNDS, InputForms.plain(min), InputForms.plain(max))) : Optional.empty();
    }

    @Override
    public JsonElement toJson(Double entry) {
        return new JsonPrimitive(new BigDecimal(InputForms.plain(entry)));
    }

    @Override
    public String text(Double entry) {
        return InputForms.plain(entry);
    }

    @Override
    public Option.Range range() {
        return new Option.Range(InputForms.plain(min), InputForms.plain(max));
    }
}
