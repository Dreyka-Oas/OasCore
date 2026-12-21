package oas.dreyka.oascore.client.screen.widget.popup.grid;

import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.api.option.ListOption;
import oas.dreyka.oascore.api.option.list.IdKind;
import oas.dreyka.oascore.client.screen.widget.CodePointBox;
import oas.dreyka.oascore.client.screen.widget.popup.grid.catalog.GridCatalog;
import oas.dreyka.oascore.client.screen.widget.popup.grid.catalog.GridEntry;

/** The search box of the grid and the cells its text leaves shown. */
final class GridSearch {
    private static final Component HINT = Component.translatable("oascore.screen.grid.search");

    private final GridLayout layout;
    private final CodePointBox box;
    private Optional<GridCatalog> catalog = Optional.empty();
    private List<GridEntry> shown = List.of();

    GridSearch(GridLayout layout, Font font, Runnable onNewSearch) {
        this.layout = layout;
        this.box = new CodePointBox(font, layout.contentWidth(), GridLayout.BOX_HEIGHT, HINT);
        box.setMaxLength(ListOption.LONGEST_ENTRY);
        box.setResponder(typed -> {
            onNewSearch.run();
            layout.scroll().to(0);
            show(typed);
        });
    }

    void keep(GridSearch previous) {
        catalog = previous.catalog;
        box.setValue(previous.box.getValue());
    }

    int catalogSize(IdKind kind, List<String> chosen) {
        if (catalog.isEmpty()) {
            catalog = Optional.of(GridCatalog.of(kind, chosen));
        }
        return catalog.map(GridCatalog::size).orElse(0);
    }

    void show() {
        show(box.getValue());
        box.setPosition(layout.contentLeft(), layout.boxTop());
        box.setFocused(true);
    }

    List<GridEntry> shown() {
        return shown;
    }

    /** Where this id is drawn, nothing when it is filtered out or scrolled away. */
    Optional<ScreenRectangle> place(String id) {
        for (int index = layout.scroll().firstShown(); index < layout.scroll().endShown(); index++) {
            if (shown.get(index).id().equals(id)) {
                return Optional.of(new ScreenRectangle(layout.cellX(index), layout.cellY(index), GridLayout.CELL, GridLayout.CELL));
            }
        }
        return Optional.empty();
    }

    CodePointBox box() {
        return box;
    }

    private void show(String typed) {
        box.setSuggestion(typed.isEmpty() ? HINT.getString() : null);
        shown = catalog.map(all -> all.matching(typed)).orElse(List.of());
        layout.scroll().showCount(shown.size());
    }
}
