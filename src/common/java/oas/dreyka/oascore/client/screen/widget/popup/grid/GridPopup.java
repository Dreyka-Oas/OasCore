package oas.dreyka.oascore.client.screen.widget.popup.grid;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.api.option.ListOption;
import oas.dreyka.oascore.api.option.Option.Parsed;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.api.option.list.IdKind;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.client.screen.model.ListEdit;
import oas.dreyka.oascore.client.screen.widget.CodePointBox;
import oas.dreyka.oascore.client.screen.widget.popup.ListPopup;
import oas.dreyka.oascore.client.screen.widget.popup.Popup;
import oas.dreyka.oascore.client.view.Canvas;
import oas.dreyka.oascore.client.view.Click;
import oas.dreyka.oascore.client.view.KeyPress;
import oas.dreyka.oascore.client.view.Typed;
import oas.dreyka.oascore.config.Numbers;

/** A list of items or entities picked like in the creative inventory: a click adds, a second click takes off. */
public final class GridPopup implements ListPopup {
    private static final Component SEARCH = Component.translatable("oascore.screen.grid.search");
    private static final Component NOT_SENT = Component.translatable("oascore.screen.not_sent");
    private static final int NONE = -1;

    private final String modId;
    private final String key;
    private final Component title;
    private final IdKind kind;
    private final ListEdit edit;
    private final Supplier<List<String>> entries;
    private final Consumer<String> submit;
    private final GridLayout layout;
    private final GridPainter painter;
    private final CodePointBox box;
    private Optional<GridCatalog> catalog = Optional.empty();
    private List<GridEntry> shown = List.of();
    private Component message = CommonComponents.EMPTY;
    private Optional<Refusal> refusal = Optional.empty();
    private int keyboardCell = NONE;
    private int rowToRestore;
    private boolean closed;

    public GridPopup(String modId, String key, Component title, Font font, int screenWidth, IdKind kind, ListEdit edit,
                     Supplier<List<String>> entries, Consumer<String> submit) {
        this.modId = modId;
        this.key = key;
        this.title = title;
        this.kind = kind;
        this.edit = edit;
        this.entries = entries;
        this.submit = submit;
        this.layout = new GridLayout(screenWidth);
        this.painter = new GridPainter(layout);
        this.box = new CodePointBox(font, layout.contentWidth(), GridLayout.BOX_HEIGHT, SEARCH, ListOption.LONGEST_ENTRY);
        box.setResponder(this::search);
    }

    public static boolean offers(IdKind kind) {
        return kind == IdKind.ITEM || kind == IdKind.ENTITY;
    }

    @Override
    public String modId() {
        return modId;
    }

    @Override
    public String key() {
        return key;
    }

    @Override
    public void keepPlace(Popup previous) {
        if (previous instanceof GridPopup grid) {
            // Kept as it is: a cell must not move under the pointer because it was just clicked.
            catalog = grid.catalog;
            box.setValue(grid.box.getValue());
            message = grid.message;
            refusal = grid.refusal;
            keyboardCell = grid.keyboardCell;
            rowToRestore = grid.layout.firstRow();
        }
    }

    @Override
    public void fit(int screenHeight) {
        if (catalog.isEmpty()) {
            catalog = Optional.of(GridCatalog.of(kind, entries.get()));
        }
        layout.fit(screenHeight, catalog.map(GridCatalog::size).orElse(0));
        show(box.getValue());
        layout.scrollTo(rowToRestore);
        box.setPosition(layout.contentLeft(), layout.boxTop());
        box.setFocused(true);
    }

    @Override
    public void answered(boolean accepted, Optional<Refusal> reason) {
        refusal = accepted ? Optional.empty() : reason;
        message = accepted ? CommonComponents.EMPTY : reason.map(ScreenTexts::entryReason).orElse(NOT_SENT);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY) {
        if (!layout.contains(mouseX, mouseY)) {
            return false;
        }
        int cell = layout.cellAt(mouseX, mouseY);
        if (cell != NONE) {
            toggle(shown.get(cell).id());
        } else if (layout.onScrollbar(mouseX, mouseY)) {
            layout.scrollToPointer(mouseY);
        } else if (layout.onBox(mouseX, mouseY)) {
            box.click(Click.left(mouseX, mouseY));
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        if (!layout.contains(mouseX, mouseY)) {
            return false;
        }
        layout.scroll(amount);
        return true;
    }

    @Override
    public boolean keyPressed(KeyPress key) {
        if (key.isConfirmation()) {
            if (keyboardCell != NONE && keyboardCell < shown.size()) {
                toggle(shown.get(keyboardCell).id());
            }
        } else if (key.isDown()) {
            moveKeyboard(keyboardCell == NONE ? layout.firstShown() + 1 : layout.columns());
        } else if (keyboardCell != NONE && key.isUp()) {
            moveKeyboard(-layout.columns());
        } else if (keyboardCell != NONE && key.isLeft()) {
            moveKeyboard(-1);
        } else if (key.isCycleFocus() || keyboardCell != NONE && key.isRight()) {
            moveKeyboard(keyboardCell == NONE ? layout.firstShown() + 1 : 1);
        } else {
            box.press(key);
        }
        return true;
    }

    @Override
    public boolean charTyped(Typed typed) {
        return box.type(typed);
    }

    @Override
    public boolean isClosed() {
        return closed;
    }

    @Override
    public void close() {
        closed = true;
        box.setFocused(false);
    }

    @Override
    public void render(Canvas canvas, Font font, int mouseX, int mouseY) {
        canvas.onTop(() -> paint(canvas, font, mouseX, mouseY));
    }

    public Optional<Refusal> refusal() {
        return refusal;
    }

    public String typedText() {
        return box.getValue();
    }

    /** Where this id is drawn, nothing when it is filtered out or scrolled away. */
    public Optional<ScreenRectangle> cell(String id) {
        for (int index = layout.firstShown(); index < layout.endShown(); index++) {
            if (shown.get(index).id().equals(id)) {
                return Optional.of(new ScreenRectangle(layout.cellX(index), layout.cellY(index), GridLayout.CELL, GridLayout.CELL));
            }
        }
        return Optional.empty();
    }

    private void paint(Canvas canvas, Font font, int mouseX, int mouseY) {
        List<String> chosen = entries.get();
        int pointed = layout.cellAt(mouseX, mouseY);
        painter.frame(canvas);
        painter.title(canvas, font, title, chosen.size() + " / " + edit.maxEntries());
        canvas.draw(box, mouseX, mouseY);
        painter.cells(canvas, font, shown, new HashSet<>(chosen), pointed == NONE ? keyboardCell : pointed);
        painter.message(canvas, font, message);
        if (pointed != NONE) {
            painter.tooltip(canvas, font, shown.get(pointed), mouseX, mouseY);
        }
    }

    private void toggle(String id) {
        List<String> chosen = entries.get();
        int index = chosen.indexOf(id);
        if (index >= 0) {
            submit.accept(edit.remove(chosen, index));
            return;
        }
        Parsed<String> added = edit.add(chosen, id);
        if (added.isAccepted()) {
            submit.accept(added.value());
        } else {
            answered(false, Optional.of(added.refusal()));
        }
    }

    private void search(String typed) {
        keyboardCell = NONE;
        layout.scrollTo(0);
        show(typed);
    }

    private void show(String typed) {
        box.setSuggestion(typed.isEmpty() ? SEARCH.getString() : null);
        shown = catalog.map(all -> all.matching(typed)).orElse(List.of());
        layout.showCount(shown.size());
    }

    private void moveKeyboard(int step) {
        if (!shown.isEmpty()) {
            keyboardCell = Numbers.clamp(keyboardCell + step, 0, shown.size() - 1);
            layout.reveal(keyboardCell);
        }
    }
}
