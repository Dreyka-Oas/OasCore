package oas.dreyka.oascore.client.screen.widget.popup;

import java.util.List;
import java.util.function.IntConsumer;
import java.util.stream.IntStream;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

public final class ChoicePopup implements Popup {
    private static final int UNSEEN = Integer.MIN_VALUE;

    private final String modId;
    private final String key;
    private final IntConsumer onPick;
    private final ChoiceWindow window;
    private final ChoicePainter painter;
    private int pointerX = UNSEEN;
    private int pointerY = UNSEEN;
    private boolean closed;

    public ChoicePopup(String modId, String key, AbstractWidget anchor, List<Component> names, int selected,
                       IntConsumer onPick) {
        this.modId = modId;
        this.key = key;
        this.onPick = onPick;
        List<Component> kept = List.copyOf(names);
        this.window = new ChoiceWindow(anchor, kept.size(), Math.max(selected, 0));
        this.painter = new ChoicePainter(anchor, kept, selected, window);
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
            window.keepPlace(choices.window);
        }
    }

    @Override
    public void fit(int screenHeight) {
        window.fit(screenHeight);
    }

    public void hover(double mouseX, double mouseY) {
        int index = window.indexAt(mouseX, mouseY);
        if (index >= 0) {
            window.highlight(index);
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
        return window.contains(mouseX, mouseY);
    }

    IntStream drawnRows() {
        return window.drawnRows();
    }

    int rowTop(int index) {
        return window.rowTop(index);
    }

    public void move(int step) {
        window.move(step);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY) {
        if (!contains(mouseX, mouseY)) {
            return false;
        }
        int index = window.indexAt(mouseX, mouseY);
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
        window.scroll(amount);
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.isSelection()) {
            pick(window.highlighted());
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
        window.followAnchor();
        follow(mouseX, mouseY);
        painter.paint(graphics, font, mouseX, mouseY);
    }

    private void pick(int index) {
        closed = true;
        onPick.accept(index);
    }
}
