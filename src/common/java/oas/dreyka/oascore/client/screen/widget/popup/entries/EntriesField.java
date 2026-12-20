package oas.dreyka.oascore.client.screen.widget.popup.entries;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.api.option.ListOption;
import oas.dreyka.oascore.api.option.Option.Parsed;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.client.screen.model.ListEdit;
import oas.dreyka.oascore.client.screen.widget.CodePointBox;
import oas.dreyka.oascore.client.view.Canvas;
import oas.dreyka.oascore.client.view.Click;
import oas.dreyka.oascore.client.view.KeyPress;
import oas.dreyka.oascore.client.view.Typed;

final class EntriesField {
    private static final Component ADD = Component.translatable("oascore.screen.list.add");
    private static final Component HINT = ADD.copy().withStyle(style -> style.withColor(ScreenTexts.GREY & 0xFFFFFF));
    private static final Component NOT_SENT = Component.translatable("oascore.screen.not_sent");

    private final EntriesLayout layout;
    private final EntriesTail tail;
    private final ListEdit edit;
    private final Supplier<List<String>> entries;
    private final Consumer<String> submit;
    private final IdSuggestions ids;
    private final CodePointBox box;
    private Optional<String> sentText = Optional.empty();

    EntriesField(EntriesLayout layout, EntriesTail tail, Font font, ListEdit edit, Supplier<List<String>> entries,
                 Consumer<String> submit, IdSuggestions ids) {
        this.layout = layout;
        this.tail = tail;
        this.edit = edit;
        this.entries = entries;
        this.submit = submit;
        this.ids = ids;
        this.box = new CodePointBox(font, layout.width() - 2 * EntriesLayout.MARGIN, EntriesLayout.BOX_HEIGHT, ADD,
            ListOption.LONGEST_ENTRY);
        box.setResponder(this::typed);
        typed("");
    }

    void keepPlace(EntriesField previous) {
        box.setValue(previous.box.getValue());
        tail.keepRefusal(previous.tail);
        sentText = previous.sentText;
    }

    boolean full() {
        return edit.isFull(entries.get());
    }

    String value() {
        return box.getValue();
    }

    void add(String text) {
        if (text.isBlank() || full()) {
            return;
        }
        Parsed<String> added = edit.add(entries.get(), text);
        if (!added.isAccepted()) {
            refuse(Optional.of(added.refusal()), ScreenTexts.entryReason(added.refusal()));
            return;
        }
        sentText = Optional.of(box.getValue());
        submit.accept(added.value());
    }

    void answered(boolean accepted, Optional<Refusal> reason) {
        if (accepted && sentText.filter(box.getValue()::equals).isPresent()) {
            box.setValue("");
        } else if (!accepted) {
            refuse(reason, reason.map(ScreenTexts::entryReason).orElse(NOT_SENT));
        }
        sentText = Optional.empty();
    }

    void click(double mouseX, double mouseY) {
        focus();
        box.click(Click.left(mouseX, mouseY));
    }

    boolean keyPressed(KeyPress key) {
        boolean choosing = tail.isChoosing();
        if (key.isConfirmation()) {
            add(tail.keyboardChoice().orElseGet(box::getValue));
        } else if (choosing && (key.isCycleFocus() || key.isDown())) {
            tail.selectNext();
        } else if (choosing && key.isUp()) {
            tail.selectPrevious();
        } else {
            focus();
            box.press(key);
        }
        return true;
    }

    boolean charTyped(Typed typed) {
        focus();
        return box.type(typed);
    }

    void unfocus() {
        box.setFocused(false);
    }

    void extract(Canvas canvas, int mouseX, int mouseY) {
        boolean full = full();
        box.setEditable(!full);
        box.setHint(full ? Component.empty() : HINT);
        if (full && box.isFocused()) {
            box.setFocused(false);
        }
        box.setPosition(layout.left() + EntriesLayout.MARGIN, layout.boxTop());
        box.setWidth(layout.width() - 2 * EntriesLayout.MARGIN);
        canvas.draw(box, mouseX, mouseY);
    }

    private void typed(String text) {
        tail.suggest(ids.matching(text, entries.get()));
    }

    private void focus() {
        if (!full() && !box.isFocused()) {
            box.setFocused(true);
        }
    }

    private void refuse(Optional<Refusal> reason, Component text) {
        tail.refuse(reason, text, layout.width() - 2 * EntriesLayout.MARGIN);
    }
}
