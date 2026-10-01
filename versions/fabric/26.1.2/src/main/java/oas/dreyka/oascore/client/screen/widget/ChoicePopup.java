package oas.dreyka.oascore.client.screen.widget;

import java.util.List;
import java.util.function.IntConsumer;
import java.util.stream.IntStream;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;

public final class ChoicePopup {
    static final int ITEM_HEIGHT = 14;
    private static final int BACKGROUND = 0xF0101010;
    private static final int BORDER = 0xFFA0A0A0;
    private static final int HOVER = 0x40FFFFFF;
    private static final int TEXT = 0xFFFFFFFF;
    private static final int SELECTED_TEXT = 0xFFFFD36B;
    private static final int TEXT_MARGIN = 6;

    private final AbstractWidget anchor;
    private final List<Component> names;
    private final int selected;
    private final IntConsumer onPick;
    private int highlighted;
    private int first;
    private int rows;
    private int top;
    private int pointerX = -1;
    private int pointerY = -1;
    private List<ShortText> labels = List.of();

    public ChoicePopup(AbstractWidget anchor, List<Component> names, int selected, IntConsumer onPick) {
        this.anchor = anchor;
        this.names = List.copyOf(names);
        this.selected = selected;
        this.onPick = onPick;
        this.highlighted = Math.max(selected, 0);
        fit(Integer.MAX_VALUE);
    }

    public void fit(int screenHeight) {
        rows = Math.clamp(screenHeight / ITEM_HEIGHT, 1, Math.max(names.size(), 1));
        top = top(anchor.getY(), anchor.getBottom(), rows * ITEM_HEIGHT, screenHeight);
        move(0);
    }

    public void hover(double mouseX, double mouseY) {
        int index = indexAt(mouseX, mouseY);
        if (index >= 0) {
            highlighted = index;
        }
    }

    public boolean contains(double mouseX, double mouseY) {
        return mouseX >= anchor.getX() && mouseX < anchor.getRight() && mouseY >= top && mouseY < top + rows * ITEM_HEIGHT;
    }

    IntStream drawnRows() {
        return IntStream.range(first, Math.min(first + rows, names.size()));
    }

    int rowTop(int index) {
        return top + (index - first) * ITEM_HEIGHT;
    }

    public void move(int step) {
        highlighted = Math.clamp(highlighted + step, 0, Math.max(names.size() - 1, 0));
        first = Math.clamp(first, highlighted - rows + 1, highlighted);
    }

    public void pickHighlighted() {
        onPick.accept(highlighted);
    }

    public void extract(GuiGraphicsExtractor graphics, Font font, int mouseX, int mouseY) {
        graphics.nextStratum();
        if (mouseX != pointerX || mouseY != pointerY) {
            pointerX = mouseX;
            pointerY = mouseY;
            hover(mouseX, mouseY);
        }
        int bottom = top + rows * ITEM_HEIGHT;
        graphics.fill(anchor.getX(), top, anchor.getRight(), bottom, BACKGROUND);
        graphics.outline(anchor.getX(), top, anchor.getWidth(), bottom - top, BORDER);
        List<ShortText> shown = labels(font);
        drawnRows().forEach(index -> {
            int itemTop = rowTop(index);
            if (index == highlighted) {
                graphics.fill(anchor.getX() + 1, itemTop, anchor.getRight() - 1, itemTop + ITEM_HEIGHT, HOVER);
            }
            int color = index == selected ? SELECTED_TEXT : TEXT;
            graphics.text(font, shown.get(index).shown(), anchor.getX() + TEXT_MARGIN, itemTop + 3, color);
        });
        int hovered = indexAt(mouseX, mouseY);
        if (hovered >= 0) {
            shown.get(hovered).tooltip(graphics, font, mouseX, mouseY);
        }
    }

    private List<ShortText> labels(Font font) {
        if (labels.isEmpty()) {
            int width = anchor.getWidth() - 2 * TEXT_MARGIN;
            labels = names.stream().map(name -> ShortText.of(font, name.getString(), width)).toList();
        }
        return labels;
    }

    public void click(double mouseX, double mouseY) {
        int index = indexAt(mouseX, mouseY);
        if (index >= 0) {
            onPick.accept(index);
        }
    }

    static int top(int anchorTop, int anchorBottom, int height, int screenHeight) {
        int top = anchorBottom + height <= screenHeight ? anchorBottom : anchorTop - height;
        return Math.clamp(top, 0, Math.max(0, screenHeight - height));
    }

    private int indexAt(double mouseX, double mouseY) {
        if (!contains(mouseX, mouseY)) {
            return -1;
        }
        int index = first + (int) ((mouseY - top) / ITEM_HEIGHT);
        return index < names.size() ? index : -1;
    }
}
