package oas.dreyka.oascore.client.screen.widget.popup.entries;

import java.util.List;
import java.util.function.Supplier;
import oas.dreyka.oascore.client.screen.model.list.ListEdit;

/** The content of the list panel, read from the list each time. */
record LiveEntries(Supplier<List<String>> entries, ListEdit edit, EntriesTail tail, IdSuggestions ids) implements EntriesContent {
    @Override
    public int count() {
        return entries.get().size();
    }

    @Override
    public boolean full() {
        return edit.isFull(entries.get());
    }

    @Override
    public int tailLines() {
        return tail.lines();
    }

    @Override
    public int tailRoom() {
        return ids.knowsAny() ? IdSuggestions.MOST_SHOWN : EntriesTail.MOST_REFUSAL_LINES;
    }
}
