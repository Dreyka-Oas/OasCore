package oas.dreyka.oascore.client.screen.widget;

import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public final class ToggleSwitch extends AbstractButton {
    public static final int WIDTH = 32;
    public static final int HEIGHT = 16;
    private static final int ON_COLOR = 0xFF3BA55C;
    private static final int OFF_COLOR = 0xFF6B6B6B;
    private static final int KNOB_COLOR = 0xFFF2F2F2;
    private static final int FOCUS_COLOR = 0xFFFFFFFF;

    private final Component name;
    private final Consumer<Boolean> onChange;
    private boolean on;

    public ToggleSwitch(Component name, boolean on, Consumer<Boolean> onChange) {
        super(0, 0, WIDTH, HEIGHT, CommonComponents.optionStatus(name, on));
        this.name = name;
        this.on = on;
        this.onChange = onChange;
    }

    public void setOn(boolean on) {
        this.on = on;
        setMessage(CommonComponents.optionStatus(name, on));
    }

    @Override
    public void onPress(InputWithModifiers input) {
        setOn(!on);
        onChange.accept(on);
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        graphics.fill(getX(), getY(), getRight(), getBottom(), on ? ON_COLOR : OFF_COLOR);
        int knobX = on ? getRight() - HEIGHT + 2 : getX() + 2;
        graphics.fill(knobX, getY() + 2, knobX + HEIGHT - 4, getBottom() - 2, KNOB_COLOR);
        if (isHoveredOrFocused()) {
            graphics.outline(getX(), getY(), getWidth(), getHeight(), FOCUS_COLOR);
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
