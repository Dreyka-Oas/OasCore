package oas.dreyka.oascore.client.screen;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import oas.dreyka.oascore.config.EditKey;
import oas.dreyka.oascore.config.sync.payload.schema.OptionSchema;

/** Puts the ids of a FlagsOption in the order of their names in the player's language, which the server does not know. */
final class FlagOrder {
    private FlagOrder() {
    }

    /** Groups keep the order their mod gave them: only a category where no line is the parent of another is sorted. */
    static List<OptionSchema> sorted(String modId, List<OptionSchema> options) {
        Set<String> parents = options.stream()
            .flatMap(option -> option.line().stream().map(line -> EditKey.of(option.optionKey(), line.parent())))
            .collect(Collectors.toSet());
        Set<String> fixed = options.stream()
            .filter(option -> option.line().isEmpty() || parents.contains(option.key()))
            .map(OptionSchema::category)
            .collect(Collectors.toSet());
        Collator names = Collator.getInstance(Locale.ROOT);
        Comparator<OptionSchema> byName = Comparator.comparing(option -> ScreenTexts.optionName(modId, option).getString(), names);
        List<OptionSchema> sorted = new ArrayList<>();
        options.stream().collect(Collectors.groupingBy(OptionSchema::category, LinkedHashMap::new, Collectors.toList()))
            .forEach((category, held) -> sorted.addAll(fixed.contains(category) ? held : held.stream().sorted(byName).toList()));
        return sorted;
    }
}
