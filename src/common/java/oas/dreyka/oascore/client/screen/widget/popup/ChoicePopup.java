package oas.dreyka.oascore.client.screen.widget.popup;

import java.util.Optional;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.stream.IntStream;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.widget.popup.bar.Bar;
import oas.dreyka.oascore.client.view.Canvas;
import oas.dreyka.oascore.client.view.KeyPress;

/** The list of choices that opens at a button. */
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

    public ChoicePopup(String modId, String key, AbstractWidget anchor, Choices choices) {
        this.modId = modId;
        this.key = key;
        this.onPick = choices.onPick();
        List<Component> kept = List.copyOf(choices.names());
        this.window = new ChoiceWindow(anchor, kept.size(), Math.max(choices.selected(), 0));
        this.painter = new ChoicePainter(anchor, kept, choices.selected(), window);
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
    public Optional<Bar> bar() {
        return window.bar();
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
    public boolean keyPressed(KeyPress key) {
        if (key.isSelection()) {
            pick(window.highlighted());
        } else if (key.isUp() || key.isDown()) {
            move(key.isDown() ? 1 : -1);
        }
        return !key.isCycleFocus();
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
    public void render(Canvas canvas, Font font, int mouseX, int mouseY) {
        window.followAnchor();
        follow(mouseX, mouseY);
        canvas.onTop(() -> painter.paint(canvas, font, mouseX, mouseY));
    }

    private void pick(int index) {
        closed = true;
        onPick.accept(index);
    }
}
