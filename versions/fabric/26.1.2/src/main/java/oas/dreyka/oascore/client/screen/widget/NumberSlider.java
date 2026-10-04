package oas.dreyka.oascore.client.screen.widget;

import java.util.function.Consumer;
import java.util.function.LongSupplier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Util;

public final class NumberSlider extends AbstractSliderButton {
    // Vanilla's MouseHandler counts two presses within 250 ms as a double click.
    static final long DOUBLE_CLICK_MILLIS = 250;
    private static final int REFUSED_COLOR = 0xFF5555;

    private final Component name;
    private final SliderScale scale;
    private final Consumer<String> commit;
    private final Runnable exactEntry;
    private final LongSupplier clock;
    private final SentValue sent = new SentValue();
    private boolean refused;
    private double beforeClick;
    private long releasedAt = -1;

    public NumberSlider(Component name, SliderScale scale, int width, Consumer<String> commit, Runnable exactEntry) {
        this(name, scale, width, commit, exactEntry, Util::getMillis);
    }

    NumberSlider(Component name, SliderScale scale, int width, Consumer<String> commit, Runnable exactEntry,
                 LongSupplier clock) {
        super(0, 0, width, 20, Component.empty(), 0);
        this.name = name;
        this.scale = scale;
        this.commit = commit;
        this.exactEntry = exactEntry;
        this.clock = clock;
    }

    public void showText(String text) {
        value = scale.fraction(text);
        sent.show(text);
        refused = false;
        updateMessage();
    }

    public void refuse(String current) {
        value = scale.fraction(current);
        sent.refuse(current);
        refused = true;
        updateMessage();
    }

    public String valueText() {
        return scale.text(value);
    }

    @Override
    protected void updateMessage() {
        MutableComponent text = Component.literal(scale.text(value));
        setMessage(refused ? text.withColor(REFUSED_COLOR) : text);
    }

    // The first click of a double click must not send: the release waits out the double click window.
    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        if (doubleClick) {
            releasedAt = -1;
            value = beforeClick;
            updateMessage();
            exactEntry.run();
            return;
        }
        if (releasedAt < 0) {
            beforeClick = value;
        }
        super.onClick(event, doubleClick);
    }

    @Override
    public void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        sendDue();
        super.extractWidgetRenderState(graphics, mouseX, mouseY, a);
    }

    @Override
    public void setFocused(boolean focused) {
        if (!focused) {
            flush();
        }
        super.setFocused(focused);
    }

    public void flush() {
        if (releasedAt >= 0) {
            releasedAt = -1;
            release();
        }
    }

    void releaseMouse() {
        releasedAt = clock.getAsLong();
    }

    void sendDue() {
        if (releasedAt >= 0 && clock.getAsLong() - releasedAt > DOUBLE_CLICK_MILLIS) {
            flush();
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.isConfirmation()) {
            exactEntry.run();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    protected MutableComponent createNarrationMessage() {
        Component value = CommonComponents.optionNameValue(name, Component.literal(scale.text(this.value)));
        return Component.translatable("gui.narrate.slider", value);
    }

    @Override
    protected void applyValue() {
        refused = false;
    }

    @Override
    public void onRelease(MouseButtonEvent event) {
        super.onRelease(event);
        releaseMouse();
    }

    void release() {
        String text = scale.text(value);
        if (sent.confirm(text)) {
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
