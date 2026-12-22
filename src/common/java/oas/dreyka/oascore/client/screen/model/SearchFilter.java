package oas.dreyka.oascore.client.screen.model;

import java.text.Normalizer;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.regex.Pattern;
import oas.dreyka.oascore.config.sync.payload.schema.OptionSchema;

/** Finds options by name or key. Case, accents and ligatures do not matter. */
public final class SearchFilter {
    private static final Pattern ACCENTS = Pattern.compile("\\p{M}+");
    private static final Map<String, String> LIGATURES = Map.of("œ", "oe", "æ", "ae", "ø", "o", "ł", "l", "ß", "ss");

    private final String query;

    public SearchFilter(String text) {
        this.query = folded(text.strip());
    }

    public boolean isEmpty() {
        return query.isEmpty();
    }

    public boolean matches(OptionSchema option, String shownName) {
        return folded(shownName).contains(query) || folded(option.key()).contains(query);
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

    private static String folded(String text) {
        String folded = ACCENTS.matcher(Normalizer.normalize(text.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)).replaceAll("");
        for (Map.Entry<String, String> ligature : LIGATURES.entrySet()) {
            folded = folded.replace(ligature.getKey(), ligature.getValue());
        }
        return folded;
    }
}
