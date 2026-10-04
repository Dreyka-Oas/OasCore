package oas.dreyka.oascore.client.screen.widget;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import oas.dreyka.oascore.api.option.ListOption;
import oas.dreyka.oascore.api.option.Parsed;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.client.screen.model.ListEdit;
import org.lwjgl.glfw.GLFW;

/** The panel under a list field: its entries with a cross each, then a box to add one, with id suggestions. */
public final class EntriesPopup implements Popup {
    static final int MOST_LINES = 8;
    private static final int FEWEST_LINES_UNDER = 3;
    private static final int MOST_REFUSAL_LINES = 3;
    private static final int LINE = 16;
    private static final int TAIL_LINE = 12;
    private static final int BOX_HEIGHT = 20;
    private static final int PADDING = 4;
    private static final int GAP = 3;
    private static final int MARGIN = 6;
    private static final int CROSS = 14;
    private static final int SCROLLBAR_WIDTH = 6;
    // The tooltip sprites draw their frame 3 pixels inside the area they are given, plus 9 of margin.
    private static final int FRAME_INSET = 4;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int RED = 0xFFFF5555;
    private static final int YELLOW = 0xFFFFFF55;
    private static final Component ADD = Component.translatable("oascore.screen.list.add");
    private static final Component HINT = ADD.copy().withColor(ScreenTexts.GREY);
    private static final Component NOT_SENT = Component.translatable("oascore.screen.not_sent");
    private static final Identifier CROSS_SPRITE = Identifier.withDefaultNamespace("widget/cross_button");
    private static final Identifier CROSS_LIT = Identifier.withDefaultNamespace("widget/cross_button_highlighted");
    private static final Identifier SCROLLER = Identifier.withDefaultNamespace("widget/scroller");
    private static final Identifier SCROLLER_BACKGROUND = Identifier.withDefaultNamespace("widget/scroller_background");

    private final String modId;
    private final String key;
    private final AbstractWidget anchor;
    private final ListEdit edit;
    private final Supplier<List<String>> entries;
    private final Consumer<String> submit;
    private final IdSuggestions ids;
    private final EditBox box;
    private final Font font;
    private List<String> suggestions = List.of();
    private Optional<Refusal> refusal = Optional.empty();
    private Optional<String> sentText = Optional.empty();
    private boolean keyboardPick;
    private int pointerX = -1;
    private int pointerY = -1;
    private List<FormattedCharSequence> refusalLines = List.of();
    private int selected = -1;
    private int first;
    private int rows;
    private int top;
    private int screenHeight = Integer.MAX_VALUE;
    private boolean closed;
    private List<String> labelled = List.of();
    private List<ShortText> labels = List.of();

    public EntriesPopup(String modId, String key, AbstractWidget anchor, Font font, ListEdit edit,
                        Supplier<List<String>> entries, Consumer<String> submit, IdSuggestions ids) {
        this.modId = modId;
        this.key = key;
        this.anchor = anchor;
        this.edit = edit;
        this.entries = entries;
        this.submit = submit;
        this.ids = ids;
        this.font = font;
        this.box = new EditBox(font, anchor.getWidth() - 2 * MARGIN, BOX_HEIGHT, ADD);
        box.setMaxLength(ListOption.LONGEST_ENTRY);
        box.setResponder(this::typed);
        typed("");
    }

    @Override
    public String modId() {
        return modId;
    }

    @Override
    public String key() {
        return key;
    }

    /** Takes over what the panel showed before the rows were rebuilt: the typed text, the refusal, the scroll. */
    public void keepPlace(Popup previous) {
        if (previous instanceof EntriesPopup panel) {
            box.setValue(panel.box.getValue());
            refusal = panel.refusal;
            refusalLines = panel.refusalLines;
            sentText = panel.sentText;
            first = panel.first;
        }
    }

    @Override
    public void fit(int screenHeight) {
        this.screenHeight = screenHeight;
        followAnchor();
    }

    private void followAnchor() {
        int count = entries.get().size();
        int tail = ids.knowsAny() ? IdSuggestions.MOST_SHOWN : MOST_REFUSAL_LINES;
        int fixed = 2 * PADDING + countHeight() + BOX_HEIGHT + GAP + tail * TAIL_LINE;
        int below = screenHeight - anchor.getBottom();
        boolean under = fixed + Math.min(count, FEWEST_LINES_UNDER) * LINE <= below || below >= anchor.getY();
        int room = under ? below : anchor.getY();
        rows = Math.clamp((room - fixed) / LINE, Math.min(count, 1), Math.min(count, MOST_LINES));
        first = Math.clamp(first, 0, Math.max(count - rows, 0));
        int wanted = under ? anchor.getBottom() : anchor.getY() - height();
        top = Math.clamp(wanted, 0, Math.max(0, screenHeight - height()));
    }

    private boolean full() {
        return edit.isFull(entries.get());
    }

    private int countHeight() {
        return full() ? TAIL_LINE : 0;
    }

    private int tailLines() {
        return refusalLines.isEmpty() ? suggestions.size() : refusalLines.size();
    }

    private int height() {
        int tail = tailLines();
        return 2 * PADDING + rows * LINE + countHeight() + BOX_HEIGHT + (tail > 0 ? GAP + tail * TAIL_LINE : 0);
    }

    private int boxTop() {
        return top + PADDING + rows * LINE + countHeight();
    }

    private int tailTop() {
        return boxTop() + BOX_HEIGHT + GAP;
    }

    private boolean scrolls() {
        return entries.get().size() > rows;
    }

    private int textRight() {
        return anchor.getRight() - MARGIN - (scrolls() ? SCROLLBAR_WIDTH + 2 : 0);
    }

    private int crossX() {
        return textRight() - CROSS;
    }

    private void typed(String text) {
        refuse(Optional.empty());
        suggestions = ids.matching(text, entries.get());
        selected = -1;
        keyboardPick = false;
    }

    private void add(String text) {
        if (text.isBlank() || full()) {
            return;
        }
        Parsed<String> added = edit.add(entries.get(), text);
        if (!added.isAccepted()) {
            refuse(Optional.of(added.refusal()));
            return;
        }
        sentText = Optional.of(box.getValue());
        submit.accept(added.value());
    }

    /** The answer to an edit this panel sent: the typed text goes once accepted, a refusal shows under the box. */
    public void answered(boolean accepted, Optional<Refusal> reason) {
        if (accepted && sentText.filter(box.getValue()::equals).isPresent()) {
            box.setValue("");
        } else if (!accepted) {
            show(reason, reason.map(ScreenTexts::entryReason).orElse(NOT_SENT));
        }
        sentText = Optional.empty();
    }

    private void refuse(Optional<Refusal> reason) {
        reason.ifPresentOrElse(why -> show(reason, ScreenTexts.entryReason(why)), () -> {
            refusal = Optional.empty();
            refusalLines = List.of();
        });
    }

    private void show(Optional<Refusal> reason, Component text) {
        refusal = reason;
        List<FormattedCharSequence> lines = font.split(text, anchor.getWidth() - 2 * MARGIN);
        refusalLines = lines.subList(0, Math.min(lines.size(), MOST_REFUSAL_LINES));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY) {
        if (!contains(mouseX, mouseY)) {
            return false;
        }
        int entry = entryAt(mouseX, mouseY);
        if (entry >= 0 && mouseX >= crossX() && mouseX < crossX() + CROSS) {
            submit.accept(edit.remove(entries.get(), entry));
        }
        if (mouseY >= boxTop() && mouseY < boxTop() + BOX_HEIGHT) {
            focusBox();
            box.mouseClicked(new MouseButtonEvent(mouseX, mouseY, new MouseButtonInfo(GLFW.GLFW_MOUSE_BUTTON_LEFT, 0)), false);
        }
        int suggestion = suggestionAt(mouseX, mouseY);
        if (suggestion >= 0) {
            add(suggestions.get(suggestion));
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        if (!contains(mouseX, mouseY)) {
            return false;
        }
        first = Math.clamp(first + (amount > 0 ? -1 : 1), 0, Math.max(entries.get().size() - rows, 0));
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        boolean choosing = !suggestions.isEmpty() && refusalLines.isEmpty();
        if (event.isConfirmation()) {
            add(choosing && keyboardPick && selected >= 0 ? suggestions.get(selected) : box.getValue());
        } else if (choosing && (event.isCycleFocus() || event.isDown())) {
            selected = (selected + 1) % suggestions.size();
            keyboardPick = true;
        } else if (choosing && event.isUp()) {
            selected = (selected <= 0 ? suggestions.size() : selected) - 1;
            keyboardPick = true;
        } else if (event.isCycleFocus()) {
            return false;
        } else {
            focusBox();
            box.keyPressed(event);
        }
        return true;
    }

    // The box takes focus at the first key, so its grey hint shows until then as vanilla only draws it unfocused.
    private void focusBox() {
        if (!full() && !box.isFocused()) {
            box.setFocused(true);
        }
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        focusBox();
        return box.charTyped(event);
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

    public String typedText() {
        return box.getValue();
    }

    public Optional<Refusal> refusal() {
        return refusal;
    }

    /** Where a drawn entry sits, its cross at the right end. */
    public ScreenRectangle line(int index) {
        return new ScreenRectangle(anchor.getX(), top + PADDING + (index - first) * LINE, textRight() - anchor.getX(), LINE);
    }

    public boolean contains(double mouseX, double mouseY) {
        return mouseX >= anchor.getX() && mouseX < anchor.getRight() && mouseY >= top && mouseY < top + height();
    }

    private int entryAt(double mouseX, double mouseY) {
        int offset = (int) Math.floor((mouseY - top - PADDING) / LINE);
        int index = first + offset;
        boolean inside = contains(mouseX, mouseY) && mouseX < textRight() && mouseY >= top + PADDING;
        return inside && offset < rows && index < entries.get().size() ? index : -1;
    }

    private int suggestionAt(double mouseX, double mouseY) {
        if (!refusalLines.isEmpty() || !contains(mouseX, mouseY) || mouseY < tailTop()) {
            return -1;
        }
        int index = (int) Math.floor((mouseY - tailTop()) / TAIL_LINE);
        return index < suggestions.size() ? index : -1;
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, Font font, int mouseX, int mouseY) {
        graphics.nextStratum();
        followAnchor();
        int left = anchor.getX();
        TooltipRenderUtil.extractTooltipBackground(graphics, left + FRAME_INSET, top + FRAME_INSET,
            anchor.getWidth() - 2 * FRAME_INSET, height() - 2 * FRAME_INSET, null);
        List<String> shown = entries.get();
        List<ShortText> names = labels(font, shown);
        int hovered = entryAt(mouseX, mouseY);
        for (int index = first; index < Math.min(first + rows, shown.size()); index++) {
            int lineTop = top + PADDING + (index - first) * LINE;
            boolean unknown = ids.isUnknown(shown.get(index));
            graphics.text(font, names.get(index).shown(), left + MARGIN, lineTop + 4, unknown ? RED : WHITE);
            boolean onCross = index == hovered && mouseX >= crossX();
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, onCross ? CROSS_LIT : CROSS_SPRITE, crossX(), lineTop + 1, CROSS, CROSS);
        }
        if (scrolls()) {
            extractScrollbar(graphics, shown.size());
        }
        if (full()) {
            String count = shown.size() + " / " + edit.maxEntries();
            graphics.text(font, count, anchor.getRight() - MARGIN - font.width(count), boxTop() - TAIL_LINE + 2, ScreenTexts.GREY);
        }
        box.setEditable(!full());
        box.setHint(full() ? Component.empty() : HINT);
        if (full() && box.isFocused()) {
            box.setFocused(false);
        }
        box.setPosition(left + MARGIN, boxTop());
        box.setWidth(anchor.getWidth() - 2 * MARGIN);
        box.extractRenderState(graphics, mouseX, mouseY, 0);
        extractTail(graphics, font, mouseX, mouseY);
        if (hovered >= 0 && mouseX < crossX()) {
            if (ids.isUnknown(shown.get(hovered))) {
                graphics.setTooltipForNextFrame(font, Component.translatable("oascore.screen.list.unknown"), mouseX, mouseY);
            } else {
                names.get(hovered).tooltip(graphics, font, mouseX, mouseY);
            }
        }
    }

    private void extractTail(GuiGraphicsExtractor graphics, Font font, int mouseX, int mouseY) {
        int left = anchor.getX() + MARGIN;
        int width = anchor.getWidth() - 2 * MARGIN;
        if (!refusalLines.isEmpty()) {
            for (int index = 0; index < refusalLines.size(); index++) {
                graphics.text(font, refusalLines.get(index), left, tailTop() + index * TAIL_LINE + 2, RED);
            }
            return;
        }
        // Like vanilla's suggestions, the pointer picks only when it moves, so a resting pointer leaves the keys alone.
        int pointed = suggestionAt(mouseX, mouseY);
        if ((mouseX != pointerX || mouseY != pointerY) && pointed >= 0) {
            selected = pointed;
            keyboardPick = false;
        }
        pointerX = mouseX;
        pointerY = mouseY;
        for (int index = 0; index < suggestions.size(); index++) {
            String id = ShortText.of(font, suggestions.get(index), width).shown();
            graphics.text(font, id, left, tailTop() + index * TAIL_LINE + 2, index == selected ? YELLOW : ScreenTexts.GREY);
        }
    }

    private void extractScrollbar(GuiGraphicsExtractor graphics, int count) {
        int x = anchor.getRight() - MARGIN - SCROLLBAR_WIDTH;
        int trackTop = top + PADDING;
        int trackHeight = rows * LINE;
        int handleHeight = Math.clamp((long) trackHeight * rows / count, 8, trackHeight);
        int handleTop = trackTop + (trackHeight - handleHeight) * first / Math.max(count - rows, 1);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SCROLLER_BACKGROUND, x, trackTop, SCROLLBAR_WIDTH, trackHeight);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SCROLLER, x, handleTop, SCROLLBAR_WIDTH, handleHeight);
    }

    private List<ShortText> labels(Font font, List<String> shown) {
        if (shown != labelled) {
            int width = crossX() - anchor.getX() - MARGIN - 2;
            labels = shown.stream().map(entry -> ShortText.of(font, ListEdit.shortName(entry), width)).toList();
            labelled = shown;
        }
        return labels;
    }
}
