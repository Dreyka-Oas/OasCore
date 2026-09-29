package oas.dreyka.oascore.client.screen.widget;

import java.util.List;
import java.util.function.IntConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;

public final class ChoicePopup {
    private static final int ITEM_HEIGHT = 14;
    private static final int BACKGROUND = 0xF0101010;
    private static final int BORDER = 0xFFA0A0A0;
    private static final int HOVER = 0x40FFFFFF;
    private static final int TEXT = 0xFFFFFFFF;
    private static final int SELECTED_TEXT = 0xFFFFD36B;

    private final AbstractWidget anchor;
    private final List<Component> names;
    private final int selected;
    private final IntConsumer onPick;
    private int highlighted;

    public ChoicePopup(AbstractWidget anchor, List<Component> names, int selected, IntConsumer onPick) {
        this.anchor = anchor;
        this.names = List.copyOf(names);
        this.selected = selected;
        this.onPick = onPick;
        this.highlighted = Math.max(selected, 0);
    }

    public void move(int step) {
        highlighted = Math.clamp(highlighted + step, 0, names.size() - 1);
    }

    public void pickHighlighted() {
        onPick.accept(highlighted);
    }

    public void extract(GuiGraphicsExtractor graphics, Font font, int mouseX, int mouseY) {
        graphics.nextStratum();
        int top = top();
        int bottom = top + names.size() * ITEM_HEIGHT;
        graphics.fill(anchor.getX(), top, anchor.getRight(), bottom, BACKGROUND);
        graphics.outline(anchor.getX(), top, anchor.getWidth(), bottom - top, BORDER);
        int hovered = indexAt(mouseX, mouseY);
        int lit = hovered >= 0 ? hovered : highlighted;
        for (int index = 0; index < names.size(); index++) {
            int itemTop = top + index * ITEM_HEIGHT;
            if (index == lit) {
                graphics.fill(anchor.getX() + 1, itemTop, anchor.getRight() - 1, itemTop + ITEM_HEIGHT, HOVER);
            }
            int color = index == selected ? SELECTED_TEXT : TEXT;
            graphics.text(font, names.get(index), anchor.getX() + 6, itemTop + 3, color);
        }
    }

    public void click(double mouseX, double mouseY) {
        int index = indexAt(mouseX, mouseY);
        if (index >= 0) {
            onPick.accept(index);
        }
    }

    private int top() {
        int height = names.size() * ITEM_HEIGHT;
        int screenHeight = Minecraft.getInstance().getWindow().getGuiScaledHeight();
        return anchor.getBottom() + height <= screenHeight ? anchor.getBottom() : anchor.getY() - height;
    }

    private int indexAt(double mouseX, double mouseY) {
        int top = top();
        if (mouseX < anchor.getX() || mouseX >= anchor.getRight() || mouseY < top) {
            return -1;
        }
        int index = (int) ((mouseY - top) / ITEM_HEIGHT);
        return index < names.size() ? index : -1;
    }
}
