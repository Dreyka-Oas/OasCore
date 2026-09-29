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
    private final SentValue sent = new SentValue();

    public NumberSlider(SliderScale scale, int width, Consumer<String> preview, Consumer<String> commit) {
        super(0, 0, width, 20, Component.empty(), 0);
        this.scale = scale;
        this.preview = preview;
        this.commit = commit;
    }

    public void showText(String text) {
        value = scale.fraction(text);
        sent.show(text);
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
        release();
    }

    void release() {
        String text = scale.text(value);
        if (sent.send(text)) {
            commit.accept(text);
        }
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        if (event.isLeft() || event.isRight()) {
            release();
            return true;
        }
        return super.keyReleased(event);
    }
}
