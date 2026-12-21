package oas.dreyka.oascore.client.screen.widget.popup.grid;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.api.option.list.IdKind;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.client.screen.widget.popup.ListPopup;
import oas.dreyka.oascore.client.screen.widget.popup.ListSource;
import oas.dreyka.oascore.client.screen.widget.popup.Popup;
import oas.dreyka.oascore.client.view.Canvas;
import oas.dreyka.oascore.client.view.KeyPress;
import oas.dreyka.oascore.client.view.Typed;

/** A list of items or entities picked like in the creative inventory: a click adds, a second click takes off. */
public final class GridPopup implements ListPopup {
    private final ListSource source;
    private final Component title;
    private final IdKind kind;
    private final GridChoice choice;
    private final GridLayout layout;
    private final GridPainter painter;
    private final GridInput input;
    private final GridSearch search;
    private Component message = CommonComponents.EMPTY;
    private Optional<Refusal> refusal = Optional.empty();
    private int rowToRestore;
    private boolean closed;

    public GridPopup(ListSource source, Component title, Font font, int screenWidth) {
        this.source = source;
        this.title = title;
        this.kind = source.edit().idKind().orElseThrow();
        this.choice = new GridChoice(source);
        this.layout = new GridLayout(screenWidth);
        this.painter = new GridPainter(layout, font);
        this.input = new GridInput(layout, this::toggle);
        this.search = new GridSearch(layout, font, input::forget);
    }

    public static boolean offers(IdKind kind) {
        return kind == IdKind.ITEM || kind == IdKind.ENTITY;
    }

    @Override
    public String modId() {
        return source.modId();
    }

    @Override
    public String key() {
        return source.key();
    }

    @Override
    public void keepPlace(Popup previous) {
        if (previous instanceof GridPopup grid) {
            // Kept as it is: a cell must not move under the pointer because it was just clicked.
            search.keep(grid.search);
            message = grid.message;
            refusal = grid.refusal;
            input.keep(grid.input);
            rowToRestore = grid.layout.scroll().firstRow();
        }
    }

    @Override
    public void fit(int screenHeight) {
        layout.fit(screenHeight, search.catalogSize(kind, choice.chosen()));
        search.show();
        layout.scroll().to(rowToRestore);
    }

    @Override
    public void answered(boolean accepted, Optional<Refusal> reason) {
        refusal = accepted ? Optional.empty() : reason;
        message = accepted ? CommonComponents.EMPTY : ScreenTexts.entryMessage(reason);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY) {
        return input.click(mouseX, mouseY, search);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        return input.wheel(mouseX, mouseY, amount);
    }

    @Override
    public boolean keyPressed(KeyPress key) {
        input.press(key, search);
        return true;
    }

    @Override
    public boolean charTyped(Typed typed) {
        return search.box().type(typed);
    }

    @Override
    public boolean isClosed() {
        return closed;
    }

    @Override
    public void close() {
        closed = true;
        search.box().setFocused(false);
    }

    @Override
    public void render(Canvas canvas, Font font, int mouseX, int mouseY) {
        canvas.onTop(() -> paint(canvas, font, mouseX, mouseY));
    }

    public Optional<Refusal> refusal() {
        return refusal;
    }

    public String typedText() {
        return search.box().getValue();
    }

    /** Where this id is drawn, nothing when it is filtered out or scrolled away. */
    public Optional<ScreenRectangle> cell(String id) {
        return search.place(id);
    }

    private void paint(Canvas canvas, Font font, int mouseX, int mouseY) {
        List<String> chosen = choice.chosen();
        int pointed = layout.cellAt(mouseX, mouseY);
        painter.frame(canvas);
        painter.title(canvas, title, choice.count(chosen));
        canvas.draw(search.box(), mouseX, mouseY);
        painter.cells(canvas, search.shown(), new HashSet<>(chosen), input.highlighted(pointed));
        painter.message(canvas, message);
        if (pointed != GridInput.NONE) {
            painter.tooltip(canvas, search.shown().get(pointed), mouseX, mouseY);
        }
    }

    private void toggle(String id) {
        choice.toggle(id).ifPresent(refused -> answered(false, Optional.of(refused)));
    }
}
