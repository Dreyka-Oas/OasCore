package oas.dreyka.oascore.client.screen.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiFunction;
import oas.dreyka.oascore.config.sync.payload.OptionSchema;

public final class SearchFilter {
    private final String query;

    public SearchFilter(String text) {
        this.query = text.strip().toLowerCase(Locale.ROOT);
    }

    public boolean isEmpty() {
        return query.isEmpty();
    }

    public boolean matches(OptionSchema option, String shownName) {
        return shownName.toLowerCase(Locale.ROOT).contains(query) || option.key().toLowerCase(Locale.ROOT).contains(query);
    }

    public Map<String, List<OptionSchema>> apply(ScreenModel model, BiFunction<String, OptionSchema, String> shownName) {
        Map<String, List<OptionSchema>> found = new LinkedHashMap<>();
        for (String modId : model.modIds()) {
            List<OptionSchema> matches = model.options(modId).stream()
                .filter(option -> matches(option, shownName.apply(modId, option)))
                .toList();
            if (!matches.isEmpty()) {
                found.put(modId, matches);
            }
        }
        return found;
    }
}
