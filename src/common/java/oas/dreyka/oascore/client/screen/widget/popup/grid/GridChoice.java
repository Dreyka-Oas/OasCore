package oas.dreyka.oascore.client.screen.widget.popup.grid;

import java.util.List;
import java.util.Optional;
import oas.dreyka.oascore.api.option.Option.Parsed;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.client.screen.widget.popup.ListSource;

/** The ids chosen in the grid: a click on one adds it, a click on a chosen one takes it off. */
final class GridChoice {
    private final ListSource source;

    GridChoice(ListSource source) {
        this.source = source;
    }

    List<String> chosen() {
        return source.entries().get();
    }

    String count(List<String> chosen) {
        return chosen.size() + " / " + source.edit().maxEntries();
    }

    Optional<Refusal> toggle(String id) {
        List<String> chosen = chosen();
        int index = chosen.indexOf(id);
        if (index >= 0) {
            source.submit().accept(source.edit().remove(chosen, index));
            return Optional.empty();
        }
        Parsed<String> added = source.edit().add(chosen, id);
        if (!added.isAccepted()) {
            return Optional.of(added.refusal());
        }
        source.submit().accept(added.value());
        return Optional.empty();
    }
}
