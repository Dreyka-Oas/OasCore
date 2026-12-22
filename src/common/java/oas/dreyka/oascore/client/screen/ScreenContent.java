package oas.dreyka.oascore.client.screen;

import java.util.List;
import java.util.Map;
import oas.dreyka.oascore.client.screen.column.ModColumn;
import oas.dreyka.oascore.client.screen.model.ScreenModel;
import oas.dreyka.oascore.client.screen.model.SearchFilter;
import oas.dreyka.oascore.client.screen.model.StatusLine;
import oas.dreyka.oascore.config.sync.payload.schema.OptionSchema;

/** What the screen shows: the selected mod or the search results, and the status line. */
public final class ScreenContent {
    private final ScreenModel model;
    private String selectedMod;
    private SearchFilter filter = new SearchFilter("");
    private int waitedTicks;

    ScreenContent(ScreenModel model, String selectedMod) {
        this.model = model;
        this.selectedMod = selectedMod;
    }

    String selectedMod() {
        return selectedMod;
    }

    void select(String modId) {
        selectedMod = modId;
    }

    public void tick() {
        if (model.state() == ScreenModel.State.WAITING) {
            waitedTicks++;
        }
    }

    public StatusLine status(boolean refused, boolean nothingShown) {
        return StatusLine.pick(refused, model.state(), !filter.isEmpty(), nothingShown).after(waitedTicks);
    }

    void show(String query, ModColumn column, OptionList list) {
        filter = new SearchFilter(query);
        if (filter.isEmpty()) {
            String shown = shownMod();
            column.showMods(model, shown);
            list.show(shown.isEmpty() ? Map.of() : Map.of(shown, FlagOrder.sorted(shown, model.options(shown))));
            return;
        }
        Map<String, List<OptionSchema>> found =
            filter.apply(model, (modId, option) -> ScreenTexts.optionName(modId, option).getString());
        found.replaceAll(FlagOrder::sorted);
        column.showMatches(model, found);
        list.show(found);
    }

    private String shownMod() {
        List<String> modIds = model.modIds();
        if (modIds.contains(selectedMod)) {
            return selectedMod;
        }
        return modIds.isEmpty() ? "" : modIds.get(0);
    }
}
