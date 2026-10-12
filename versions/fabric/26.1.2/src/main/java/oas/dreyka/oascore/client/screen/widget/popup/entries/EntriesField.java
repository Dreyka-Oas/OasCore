package oas.dreyka.oascore.client.screen.widget.popup.entries;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.api.option.ListOption;
import oas.dreyka.oascore.api.option.Option.Parsed;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.client.screen.model.ListEdit;
import org.lwjgl.glfw.GLFW;

final class EntriesField {
    private static final Component ADD = Component.translatable("oascore.screen.list.add");
    private static final Component HINT = ADD.copy().withColor(ScreenTexts.GREY);
    private static final Component NOT_SENT = Component.translatable("oascore.screen.not_sent");

    private final EntriesLayout layout;
    private final EntriesTail tail;
    private final ListEdit edit;
    private final Supplier<List<String>> entries;
    private final Consumer<String> submit;
    private final IdSuggestions ids;
    private final EditBox box;
    private Optional<String> sentText = Optional.empty();

    EntriesField(EntriesLayout layout, EntriesTail tail, Font font, ListEdit edit, Supplier<List<String>> entries,
                 Consumer<String> submit, IdSuggestions ids) {
        this.layout = layout;
        this.tail = tail;
        this.edit = edit;
        this.entries = entries;
        this.submit = submit;
        this.ids = ids;
        this.box = new EditBox(font, layout.width() - 2 * EntriesLayout.MARGIN, EntriesLayout.BOX_HEIGHT, ADD);
        box.setMaxLength(ListOption.LONGEST_ENTRY);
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
        box.mouseClicked(new MouseButtonEvent(mouseX, mouseY, new MouseButtonInfo(GLFW.GLFW_MOUSE_BUTTON_LEFT, 0)), false);
    }

    boolean keyPressed(KeyEvent event) {
        boolean choosing = tail.isChoosing();
        if (event.isConfirmation()) {
            add(tail.keyboardChoice().orElseGet(box::getValue));
        } else if (choosing && (event.isCycleFocus() || event.isDown())) {
            tail.selectNext();
        } else if (choosing && event.isUp()) {
            tail.selectPrevious();
        } else if (event.isCycleFocus()) {
            return false;
        } else {
            focus();
            box.keyPressed(event);
        }
        return true;
    }

    boolean charTyped(CharacterEvent event) {
        focus();
        return box.charTyped(event);
    }

    void unfocus() {
        box.setFocused(false);
    }

    void extract(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        boolean full = full();
        box.setEditable(!full);
        box.setHint(full ? Component.empty() : HINT);
        if (full && box.isFocused()) {
            box.setFocused(false);
        }
        box.setPosition(layout.left() + EntriesLayout.MARGIN, layout.boxTop());
        box.setWidth(layout.width() - 2 * EntriesLayout.MARGIN);
        box.extractRenderState(graphics, mouseX, mouseY, 0);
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
