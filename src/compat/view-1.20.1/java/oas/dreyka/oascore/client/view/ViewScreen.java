package oas.dreyka.oascore.client.view;

import java.util.Optional;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** A screen of the game with one set of methods to fill in, whatever the version calls its own. */
public abstract class ViewScreen extends Screen {
    private PointerHold hold = PointerHold.NONE;

    protected ViewScreen(Component title) {
        super(title);
    }

    /** Adds the widgets, at each change of size too. */
    protected abstract void build();

    /** Draws over the widgets. */
    protected abstract void draw(Canvas canvas, int mouseX, int mouseY);

    /** True when something over the widgets has the pointer. */
    protected boolean hidesPointer() {
        return false;
    }

    protected Optional<GuiEventListener> firstFocus() {
        return Optional.empty();
    }

    /** The takes methods see the input before the widgets, true keeps it from them. */
    protected boolean takesClick(Click click) {
        return false;
    }

    protected boolean takesScroll(double mouseX, double mouseY, double amount) {
        return false;
    }

    protected boolean takesKey(KeyPress key) {
        return false;
    }

    protected boolean takesText(Typed typed) {
        return false;
    }

    public final void holds(PointerHold held) {
        hold = held;
    }

    protected void dropFocus() {
        ComponentPath path = getCurrentFocusPath();
        if (path != null) {
            path.applyFocus(false);
        }
    }

    @Override
    protected final void init() {
        build();
        firstFocus().ifPresent(this::setInitialFocus);
    }

    /** Focus given again to its owner would take it away first, and the list would lose the box being typed in. */
    @Override
    public void setFocused(GuiEventListener widget) {
        if (widget != getFocused()) {
            super.setFocused(widget);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, hidesPointer() ? -1 : mouseX, mouseY, partialTick);
        draw(new Canvas(graphics), mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        OldClicks.next(button);
        return takesClick(new Click(mouseX, mouseY, button, 0, OldClicks.doubled())) || super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (hold.release()) {
            return true;
        }
        if (isDragging() && getFocused() != null) {
            // The game only tells the widget under the pointer, a drag let go elsewhere would never end.
            setDragging(false);
            return getFocused().mouseReleased(mouseX, mouseY, button);
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        return hold.drag(mouseY) || super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        return takesScroll(mouseX, mouseY, amount) || super.mouseScrolled(mouseX, mouseY, amount);
    }

    @Override
    public boolean keyPressed(int key, int scancode, int modifiers) {
        return takesKey(new KeyPress(key, scancode, modifiers)) || super.keyPressed(key, scancode, modifiers);
    }

    @Override
    public boolean charTyped(char letter, int modifiers) {
        return takesText(new Typed(letter, modifiers)) || super.charTyped(letter, modifiers);
    }
}
