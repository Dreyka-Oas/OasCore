package oas.dreyka.oascore.client.screen;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.column.ModColumn;
import oas.dreyka.oascore.client.screen.model.ScreenModel;
import oas.dreyka.oascore.client.screen.model.SearchFilter;
import oas.dreyka.oascore.client.screen.model.StatusLine;
import oas.dreyka.oascore.config.sync.payload.OptionSchema;

final class ScreenContent {
    private final ScreenModel model;
    private String selectedMod;
    private SearchFilter filter = new SearchFilter("");
    private int waitedTicks;

    ScreenContent(ScreenModel model, String selectedMod) {
        this.model = model;
        this.selectedMod = selectedMod;
    }

    void select(String modId) {
        selectedMod = modId;
    }

    void tick() {
        if (model.state() == ScreenModel.State.WAITING) {
            waitedTicks++;
        }
    }

    Component statusText(Optional<Component> refusal, boolean nothingShown) {
        StatusLine status = StatusLine.pick(refusal.isPresent(), model.state(), !filter.isEmpty(), nothingShown)
            .after(waitedTicks);
        return switch (status) {
            case NONE -> Component.empty();
            case REFUSAL -> refusal.orElseThrow();
            case LOADING, NO_ANSWER, NO_MODS, NO_RESULTS, DISPLAY_ONLY, NO_OASCORE ->
                Component.translatable(status.translationKey());
        };
    }

    void show(String query, ModColumn column, OptionList list) {
        filter = new SearchFilter(query);
        if (filter.isEmpty()) {
            String shown = shownMod();
            column.showMods(model, shown);
            list.show(shown.isEmpty() ? Map.of() : Map.of(shown, model.options(shown)));
            return;
        }
        Map<String, List<OptionSchema>> found =
            filter.apply(model, (modId, option) -> ScreenTexts.optionName(modId, option).getString());
        column.showMatches(model, found);
        list.show(found);
    }

    private String shownMod() {
        List<String> modIds = model.modIds();
        if (modIds.contains(selectedMod)) {
            return selectedMod;
        }
        return modIds.isEmpty() ? "" : modIds.getFirst();
    }
}
