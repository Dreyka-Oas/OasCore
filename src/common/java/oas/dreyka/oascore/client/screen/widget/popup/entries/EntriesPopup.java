package oas.dreyka.oascore.client.screen.widget.popup.entries;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.client.screen.model.ListEdit;
import oas.dreyka.oascore.client.screen.widget.popup.ListPopup;
import oas.dreyka.oascore.client.screen.widget.popup.ListSource;
import oas.dreyka.oascore.client.screen.widget.popup.Popup;
import oas.dreyka.oascore.client.view.Canvas;
import oas.dreyka.oascore.client.view.KeyPress;
import oas.dreyka.oascore.client.view.Typed;

public final class EntriesPopup implements ListPopup {
    private static final int FRAME_INSET = 4;

    private final String modId;
    private final String key;
    private final ListEdit edit;
    private final Supplier<List<String>> entries;
    private final Consumer<String> submit;
    private final EntriesLayout layout;
    private final EntriesTail tail;
    private final EntriesLines lines;
    private final EntriesField field;
    private boolean closed;

    public EntriesPopup(ListSource source, AbstractWidget anchor, Font font, IdSuggestions ids) {
        this.modId = source.modId();
        this.key = source.key();
        this.edit = source.edit();
        this.entries = source.entries();
        this.submit = source.submit();
        this.tail = new EntriesTail(font);
        this.layout = new EntriesLayout(anchor, new LiveEntries(entries, edit, tail, ids));
        this.lines = new EntriesLines(layout, font, ids::isUnknown);
        this.field = new EntriesField(layout, tail, source, ids);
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
    public boolean mouseClicked(double mouseX, double mouseY) {
        if (!contains(mouseX, mouseY)) {
            return false;
        }
        int entry = layout.entryAt(mouseX, mouseY);
        if (entry >= 0 && layout.onCross(mouseX)) {
            submit.accept(edit.remove(entries.get(), entry));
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
        layout.scroll(amount);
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
        List<String> shown = entries.get();
        lines.extract(canvas, shown, mouseX, mouseY);
        if (field.full()) {
            lines.extractCount(canvas, shown.size() + " / " + edit.maxEntries());
        }
        field.extract(canvas, mouseX, mouseY);
        tail.extract(canvas, layout, mouseX, mouseY);
        lines.extractTooltip(canvas, shown, mouseX, mouseY);
    }
}
