package oas.dreyka.oascore.config.io.read;

import com.google.gson.JsonElement;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import oas.dreyka.oascore.api.option.BoolOption;
import oas.dreyka.oascore.api.option.ChoiceOption;
import oas.dreyka.oascore.api.option.DoubleOption;
import oas.dreyka.oascore.api.option.FlagsOption;
import oas.dreyka.oascore.api.option.IntOption;
import oas.dreyka.oascore.api.option.ListOption;
import oas.dreyka.oascore.api.option.Option;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.config.Setting;
import oas.dreyka.oascore.config.io.LoadReport;
import oas.dreyka.oascore.config.io.read.ConfigFileReader.Found;

/** Reads the value of one option, brings it inside its bounds and reports what was wrong. */
final class ValueReader {
    private ValueReader() {
    }

    static <T> Optional<Found<?>> read(Setting<T> setting, JsonElement element, List<LoadReport.Problem> problems) {
        Option<T> option = setting.option();
        Optional<T> value = option.fromJson(element);
        if (value.isEmpty()) {
            problems.add(new LoadReport.Problem(LoadReport.Kind.WRONG_TYPE, option.key(), expected(option)));
            return Optional.empty();
        }
        T kept = value.get();
        boolean entriesDropped = element.isJsonArray() && kept instanceof List<?> list && list.size() < element.getAsJsonArray().size()
            || element.isJsonObject() && kept instanceof Map<?, ?> lines && lines.size() < element.getAsJsonObject().size();
        Optional<Refusal> refusal = option.check(kept);
        if (refusal.isPresent()) {
            kept = option.clamp(kept);
        }
        boolean badId = refusal.filter(refused -> refused.reason() == Refusal.Reason.BAD_ID).isPresent();
        if (entriesDropped || badId) {
            problems.add(new LoadReport.Problem(LoadReport.Kind.DROPPED_LIST_ENTRY, option.key(), option.format(kept)));
        }
        if (refusal.isPresent() && !badId) {
            problems.add(new LoadReport.Problem(LoadReport.Kind.OUT_OF_BOUNDS, option.key(), option.format(kept)));
        }
        return Optional.of(new Found<>(setting, kept));
    }

    private static String expected(Option<?> option) {
        if (option instanceof ChoiceOption<?> choice) {
            return "one of " + String.join(", ", choice.names());
        }
        if (option instanceof ListOption<?> list) {
            return switch (list.flavour()) {
                case TEXT -> "a list of texts";
                case INTEGER -> "a list of whole numbers";
                case DECIMAL -> "a list of numbers";
                case ID -> "a list of ids";
            };
        }
        if (option instanceof FlagsOption<?> flags) {
            return "lists of " + String.join(", ", flags.names()) + ", one per name";
        }
        if (option instanceof BoolOption) {
            return "true or false";
        }
        if (option instanceof IntOption) {
            return "a whole number";
        }
        return option instanceof DoubleOption ? "a number" : "a text";
    }
}
