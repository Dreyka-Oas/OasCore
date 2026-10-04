package oas.dreyka.oascore.client.screen.widget;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import oas.dreyka.oascore.api.option.IdKind;
import oas.dreyka.oascore.client.screen.IdLookup;

public final class IdSuggestions {
    static final int MOST_SHOWN = 6;

    private final Set<String> known;
    private final List<String> sorted;

    private IdSuggestions(Set<String> known) {
        this.known = known;
        this.sorted = known.stream().sorted().toList();
    }

    public static IdSuggestions of(IdLookup lookup, IdKind kind) {
        return new IdSuggestions(Set.copyOf(lookup.ids(kind)));
    }

    public static IdSuggestions none() {
        return new IdSuggestions(Set.of());
    }

    public List<String> matching(String typed, List<String> taken) {
        String wanted = typed.strip().toLowerCase(Locale.ROOT);
        if (wanted.isEmpty()) {
            return List.of();
        }
        return sorted.stream()
            .filter(id -> id.startsWith(wanted) || id.substring(id.indexOf(':') + 1).startsWith(wanted))
            .filter(id -> !taken.contains(id))
            .limit(MOST_SHOWN)
            .toList();
    }

    public boolean knowsAny() {
        return !known.isEmpty();
    }

    /** Only a kind the game lists can call an id unknown; a modded id may still register later. */
    public boolean isUnknown(String id) {
        return !known.isEmpty() && !known.contains(id);
    }
}
