package oas.dreyka.oascore.client.screen.widget.popup.grid;

import java.util.List;
import java.util.function.Consumer;
import oas.dreyka.oascore.client.screen.widget.popup.grid.catalog.GridEntry;
import oas.dreyka.oascore.client.view.Click;
import oas.dreyka.oascore.client.view.KeyPress;
import oas.dreyka.oascore.config.Numbers;

/** Turns clicks, wheel turns and keys into grid actions; the arrow keys stand on no cell until one is pressed. */
final class GridInput {
    static final int NONE = -1;

    private final GridLayout layout;
    private final Consumer<String> toggle;
    private int cell = NONE;

    GridInput(GridLayout layout, Consumer<String> toggle) {
        this.layout = layout;
        this.toggle = toggle;
    }

    void keep(GridInput previous) {
        cell = previous.cell;
    }

    void forget() {
        cell = NONE;
    }

    int highlighted(int pointed) {
        return pointed == NONE ? cell : pointed;
    }

    boolean click(double mouseX, double mouseY, GridSearch search) {
        if (!layout.contains(mouseX, mouseY)) {
            return false;
        }
        int clicked = layout.cellAt(mouseX, mouseY);
        if (clicked != NONE) {
            toggle.accept(search.shown().get(clicked).id());
        } else if (layout.scroll().onBar(mouseX, mouseY)) {
            layout.scroll().toPointer(mouseY);
        } else if (layout.onBox(mouseX, mouseY)) {
            search.box().click(Click.left(mouseX, mouseY));
        }
        return true;
    }

    boolean wheel(double mouseX, double mouseY, double amount) {
        if (!layout.contains(mouseX, mouseY)) {
            return false;
        }
        layout.scroll().by(amount);
        return true;
    }

    void press(KeyPress key, GridSearch search) {
        List<GridEntry> shown = search.shown();
        if (key.isConfirmation()) {
            if (cell != NONE && cell < shown.size()) {
                toggle.accept(shown.get(cell).id());
            }
        } else if (!move(key, shown.size())) {
            search.box().press(key);
        }
    }

    private boolean move(KeyPress key, int shownCount) {
        int step;
        if (key.isDown()) {
            step = cell == NONE ? layout.scroll().firstShown() + 1 : layout.columns();
        } else if (cell != NONE && key.isUp()) {
            step = -layout.columns();
        } else if (cell != NONE && key.isLeft()) {
            step = -1;
        } else if (key.isCycleFocus() || cell != NONE && key.isRight()) {
            step = cell == NONE ? layout.scroll().firstShown() + 1 : 1;
        } else {
            return false;
        }
        if (shownCount > 0) {
            cell = Numbers.clamp(cell + step, 0, shownCount - 1);
            layout.scroll().reveal(cell);
        }
        return true;
    }
}
