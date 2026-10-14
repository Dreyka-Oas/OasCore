package oas.dreyka.oascore.client.screen.widget.popup;

import java.util.List;
import java.util.function.IntConsumer;
import java.util.stream.IntStream;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import oas.dreyka.oascore.client.screen.widget.ShortText;

public final class ChoicePopup implements Popup {
    static final int ITEM_HEIGHT = 14;
    private static final int PADDING = 3;
    private static final int FRAME_INSET = 4;
    private static final int SCROLLBAR_WIDTH = 6;
    private static final int SCROLLBAR_INSET = 3;
    private static final int TEXT_MARGIN = 6;
    private static final int HOVER = 0x33FFFFFF;
    private static final int TEXT = 0xFFFFFFFF;
    private static final int CURRENT_TEXT = 0xFFFFFF55;
    private static final Identifier SCROLLER = Identifier.withDefaultNamespace("widget/scroller");
    private static final Identifier SCROLLER_BACKGROUND = Identifier.withDefaultNamespace("widget/scroller_background");
    private static final Identifier CHECKMARK = Identifier.withDefaultNamespace("icon/checkmark");
    private static final int CHECKMARK_WIDTH = 9;
    private static final int CHECKMARK_HEIGHT = 8;
    private static final int UNSEEN = Integer.MIN_VALUE;

    private final String modId;
    private final String key;
    private final AbstractWidget anchor;
    private final List<Component> names;
    private final int selected;
    private final IntConsumer onPick;
    private int highlighted;
    private int first;
    private int rows;
    private int top;
    private int screenHeight = Integer.MAX_VALUE;
    private int pointerX = UNSEEN;
    private int pointerY = UNSEEN;
    private boolean closed;
    private List<ShortText> labels = List.of();

    public ChoicePopup(String modId, String key, AbstractWidget anchor, List<Component> names, int selected,
                       IntConsumer onPick) {
        this.modId = modId;
        this.key = key;
        this.anchor = anchor;
        this.names = List.copyOf(names);
        this.selected = selected;
        this.onPick = onPick;
        this.highlighted = Math.max(selected, 0);
        fit(Integer.MAX_VALUE);
    }

    @Override
    public String modId() {
        return modId;
    }

    @Override
    public String key() {
        return key;
    }

    public void keepPlace(Popup previous) {
        if (previous instanceof ChoicePopup choices) {
            highlighted = Math.clamp(choices.highlighted, 0, Math.max(names.size() - 1, 0));
            first = choices.first;
        }
    }

    @Override
    public void fit(int screenHeight) {
        this.screenHeight = screenHeight;
        followAnchor();
        move(0);
    }

    private void followAnchor() {
        int below = screenHeight - anchor.getBottom();
        int whole = names.size() * ITEM_HEIGHT + 2 * PADDING;
        int room = whole <= below ? below : Math.max(below, anchor.getY());
        rows = Math.clamp((room - 2 * PADDING) / ITEM_HEIGHT, 1, Math.max(names.size(), 1));
        first = Math.clamp(first, 0, Math.max(names.size() - rows, 0));
        top = top(anchor.getY(), anchor.getBottom(), height(), screenHeight);
    }

    public void hover(double mouseX, double mouseY) {
        int index = indexAt(mouseX, mouseY);
        if (index >= 0) {
            highlighted = index;
        }
    }

    void follow(int mouseX, int mouseY) {
        boolean seen = pointerX != UNSEEN;
        if (mouseX != pointerX || mouseY != pointerY) {
            pointerX = mouseX;
            pointerY = mouseY;
            if (seen) {
                hover(mouseX, mouseY);
            }
        }
    }

    public boolean contains(double mouseX, double mouseY) {
        return mouseX >= anchor.getX() && mouseX < anchor.getRight() && mouseY >= top && mouseY < top + height();
    }

    IntStream drawnRows() {
        return IntStream.range(first, Math.min(first + rows, names.size()));
    }

    int rowTop(int index) {
        return top + PADDING + (index - first) * ITEM_HEIGHT;
    }

    public void move(int step) {
        highlighted = Math.clamp(highlighted + step, 0, Math.max(names.size() - 1, 0));
        first = Math.clamp(first, highlighted - rows + 1, highlighted);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY) {
        if (!contains(mouseX, mouseY)) {
            return false;
        }
        int index = indexAt(mouseX, mouseY);
        if (index >= 0) {
            pick(index);
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        if (!contains(mouseX, mouseY)) {
            return false;
        }
        first = Math.clamp(first + (amount > 0 ? -1 : 1), 0, Math.max(names.size() - rows, 0));
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.isSelection()) {
            pick(highlighted);
        } else if (event.isUp() || event.isDown()) {
            move(event.isDown() ? 1 : -1);
        }
        return !event.isCycleFocus();
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        return false;
    }

    @Override
    public boolean isClosed() {
        return closed;
    }

    @Override
    public void close() {
        closed = true;
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, Font font, int mouseX, int mouseY) {
        graphics.nextStratum();
        followAnchor();
        follow(mouseX, mouseY);
        TooltipRenderUtil.extractTooltipBackground(graphics, anchor.getX() + FRAME_INSET, top + FRAME_INSET,
            anchor.getWidth() - 2 * FRAME_INSET, height() - 2 * FRAME_INSET, null);
        int textRight = scrolls() ? scrollbarX() : anchor.getRight() - SCROLLBAR_INSET;
        List<ShortText> shown = labels(font);
        drawnRows().forEach(index -> {
            int itemTop = rowTop(index);
            if (index == highlighted) {
                graphics.fill(anchor.getX() + 2, itemTop, textRight, itemTop + ITEM_HEIGHT, HOVER);
            }
            boolean current = index == selected;
            graphics.text(font, shown.get(index).shown(), anchor.getX() + TEXT_MARGIN, itemTop + 3, current ? CURRENT_TEXT : TEXT);
            if (current) {
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, CHECKMARK, textRight - CHECKMARK_WIDTH - 3,
                    itemTop + (ITEM_HEIGHT - CHECKMARK_HEIGHT) / 2, CHECKMARK_WIDTH, CHECKMARK_HEIGHT);
            }
        });
        if (scrolls()) {
            extractScrollbar(graphics);
        }
        int hovered = indexAt(mouseX, mouseY);
        if (hovered >= 0) {
            shown.get(hovered).tooltip(graphics, font, mouseX, mouseY);
        }
    }

    private void extractScrollbar(GuiGraphicsExtractor graphics) {
        int trackTop = top + PADDING;
        int trackHeight = rows * ITEM_HEIGHT;
        int handleHeight = Math.clamp((long) trackHeight * rows / names.size(), 8, trackHeight);
        int handleTop = trackTop + (trackHeight - handleHeight) * first / Math.max(names.size() - rows, 1);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SCROLLER_BACKGROUND, scrollbarX(), trackTop, SCROLLBAR_WIDTH, trackHeight);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SCROLLER, scrollbarX(), handleTop, SCROLLBAR_WIDTH, handleHeight);
    }

    private List<ShortText> labels(Font font) {
        if (labels.isEmpty()) {
            int checkRoom = CHECKMARK_WIDTH + 6;
            int width = anchor.getWidth() - 2 * TEXT_MARGIN - checkRoom - (scrolls() ? SCROLLBAR_WIDTH : 0);
            labels = names.stream().map(name -> ShortText.of(font, name.getString(), width)).toList();
        }
        return labels;
    }

    private void pick(int index) {
        closed = true;
        onPick.accept(index);
    }

    private boolean scrolls() {
        return names.size() > rows;
    }

    private int scrollbarX() {
        return anchor.getRight() - SCROLLBAR_INSET - SCROLLBAR_WIDTH;
    }

    private int height() {
        return rows * ITEM_HEIGHT + 2 * PADDING;
    }

    static int top(int anchorTop, int anchorBottom, int height, int screenHeight) {
        int top = anchorBottom + height <= screenHeight ? anchorBottom : anchorTop - height;
        return Math.clamp(top, 0, Math.max(0, screenHeight - height));
    }

    private int indexAt(double mouseX, double mouseY) {
        if (!contains(mouseX, mouseY) || (scrolls() && mouseX >= scrollbarX())) {
            return -1;
        }
        int offset = (int) Math.floor((mouseY - top - PADDING) / ITEM_HEIGHT);
        int index = first + offset;
        return offset >= 0 && offset < rows && index < names.size() ? index : -1;
    }
}
