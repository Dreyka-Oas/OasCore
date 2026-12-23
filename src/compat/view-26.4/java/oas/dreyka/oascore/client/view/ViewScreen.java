package oas.dreyka.oascore.client.view;

import java.util.Optional;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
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
        clearFocus();
    }

    @Override
    protected final void init() {
        build();
    }

    @Override
    protected void setInitialFocus() {
        firstFocus().ifPresentOrElse(this::setInitialFocus, super::setInitialFocus);
    }

    /** Focus given again to its owner would take it away first, and the list would lose the box being typed in. */
    @Override
    public void setFocused(GuiEventListener widget) {
        if (widget != getFocused()) {
            super.setFocused(widget);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        if (hidesPointer()) {
            graphics.extractWithoutMouse(() -> super.extractRenderState(graphics));
        } else {
            super.extractRenderState(graphics);
        }
        draw(new Canvas(graphics), graphics.mouseX(), graphics.mouseY());
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        return takesClick(Inputs.of(event, doubled)) || super.mouseClicked(event, doubled);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        return hold.drag(event.y()) || super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        return hold.release() || super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double sideways, double amount) {
        return takesScroll(mouseX, mouseY, amount) || super.mouseScrolled(mouseX, mouseY, sideways, amount);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        return takesKey(Inputs.of(event)) || super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        return takesText(new Typed(event.codepoint(), 0)) || super.charTyped(event);
    }
}
