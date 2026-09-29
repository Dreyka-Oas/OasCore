package oas.dreyka.oascore.client.screen.widget;

import java.util.function.Consumer;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class NumberSlider extends AbstractSliderButton {
    private final SliderScale scale;
    private final Consumer<String> preview;
    private final Consumer<String> commit;

    public NumberSlider(SliderScale scale, int width, Consumer<String> preview, Consumer<String> commit) {
        super(0, 0, width, 20, Component.empty(), 0);
        this.scale = scale;
        this.preview = preview;
        this.commit = commit;
    }

    public void showText(String text) {
        value = scale.fraction(text);
    }

    @Override
    protected void updateMessage() {
    }

    @Override
    protected void applyValue() {
        preview.accept(scale.text(value));
    }

    @Override
    public void onRelease(MouseButtonEvent event) {
        super.onRelease(event);
        commit.accept(scale.text(value));
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        boolean handled = super.keyPressed(event);
        if (handled && (event.isLeft() || event.isRight())) {
            commit.accept(scale.text(value));
        }
        return handled;
    }
}
