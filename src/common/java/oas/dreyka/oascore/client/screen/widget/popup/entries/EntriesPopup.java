package oas.dreyka.oascore.client.screen.widget.popup.entries;

import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.client.screen.widget.popup.bar.Bar;
import oas.dreyka.oascore.client.screen.widget.popup.ListPopup;
import oas.dreyka.oascore.client.screen.widget.popup.ListSource;
import oas.dreyka.oascore.client.screen.widget.popup.Popup;
import oas.dreyka.oascore.client.view.Canvas;
import oas.dreyka.oascore.client.view.KeyPress;
import oas.dreyka.oascore.client.view.Typed;

/** The panel where entries are added to a list and removed from it. */
public final class EntriesPopup implements ListPopup {
    private static final int FRAME_INSET = 4;

    private final ListSource source;
    private final EntriesLayout layout;
    private final EntriesTail tail;
    private final EntriesLines lines;
    private final EntriesField field;
    private boolean closed;

    public EntriesPopup(ListSource source, AbstractWidget anchor, Font font, IdSuggestions ids) {
        this.source = source;
        this.tail = new EntriesTail(font);
        this.layout = new EntriesLayout(anchor, new LiveEntries(source.entries(), source.edit(), tail, ids));
        this.lines = new EntriesLines(layout, font, ids::isUnknown);
        this.field = new EntriesField(layout, tail, source, ids);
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
        if (previous instanceof EntriesPopup panel) {
            field.keepPlace(panel.field);
            layout.keepFirst(panel.layout);
        }
    }

    @Override
    public void fit(int screenHeight) {
        layout.fit(screenHeight);
    }

    @Override
    public void answered(boolean accepted, Optional<Refusal> reason) {
        field.answered(accepted, reason);
    }

    @Override
    public Optional<Bar> bar() {
        return lines.bar();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY) {
        if (!contains(mouseX, mouseY)) {
            return false;
        }
        int entry = layout.entryAt(mouseX, mouseY);
        if (entry >= 0 && layout.onCross(mouseX)) {
            source.submit().accept(source.edit().remove(source.entries().get(), entry));
        }
        if (layout.onBox(mouseY)) {
            field.click(mouseX, mouseY);
        }
        tail.suggestionOnLine(layout.tailLineAt(mouseX, mouseY)).ifPresent(field::add);
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        if (!contains(mouseX, mouseY)) {
            return false;
        }
        layout.scrollTo(layout.first() + (amount > 0 ? -1 : 1));
        return true;
    }

    @Override
    public boolean keyPressed(KeyPress key) {
        return field.keyPressed(key);
    }

    @Override
    public boolean charTyped(Typed typed) {
        return field.charTyped(typed);
    }

    @Override
    public boolean isClosed() {
        return closed;
    }

    @Override
    public void close() {
        closed = true;
        field.unfocus();
    }

    public String typedText() {
        return field.value();
    }

    public Optional<Refusal> refusal() {
        return tail.refusal();
    }

    public ScreenRectangle line(int index) {
        return layout.line(index);
    }

    public boolean contains(double mouseX, double mouseY) {
        return layout.contains(mouseX, mouseY);
    }

    @Override
    public void render(Canvas canvas, Font font, int mouseX, int mouseY) {
        layout.follow();
        canvas.onTop(() -> paint(canvas, font, mouseX, mouseY));
    }

    private void paint(Canvas canvas, Font font, int mouseX, int mouseY) {
        canvas.frame(layout.left() + FRAME_INSET, layout.top() + FRAME_INSET,
            layout.width() - 2 * FRAME_INSET, layout.height() - 2 * FRAME_INSET);
        List<String> shown = source.entries().get();
        lines.extract(canvas, shown, mouseX, mouseY);
        if (field.full()) {
            lines.extractCount(canvas, shown.size() + " / " + source.edit().maxEntries());
        }
        field.extract(canvas, mouseX, mouseY);
        tail.extract(canvas, layout, mouseX, mouseY);
        lines.extractTooltip(canvas, shown, mouseX, mouseY);
    }
}
