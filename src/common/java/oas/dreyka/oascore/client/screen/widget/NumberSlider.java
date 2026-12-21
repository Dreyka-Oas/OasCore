package oas.dreyka.oascore.client.screen.widget;

import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import oas.dreyka.oascore.client.screen.ScreenLayout;
import oas.dreyka.oascore.client.view.KeyPress;
import oas.dreyka.oascore.client.view.ViewSlider;

public final class NumberSlider extends ViewSlider {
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
        this(name, scale, width, commit, exactEntry, () -> TimeUnit.NANOSECONDS.toMillis(System.nanoTime()));
    }

    NumberSlider(Component name, SliderScale scale, int width, Consumer<String> commit, Runnable exactEntry,
                 LongSupplier clock) {
        super(width, ScreenLayout.WIDGET_HEIGHT);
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
        setMessage(refused ? text.withStyle(style -> style.withColor(REFUSED_COLOR)) : text);
    }

    @Override
    protected boolean takesClick(boolean doubled) {
        if (doubled) {
            releasedAt = -1;
            value = beforeClick;
            updateMessage();
            exactEntry.run();
            return true;
        }
        if (releasedAt < 0) {
            beforeClick = value;
        }
        return false;
    }

    @Override
    protected void beforeDraw() {
        sendDue();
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
    protected boolean takesKey(KeyPress key) {
        if (!key.isConfirmation()) {
            return false;
        }
        exactEntry.run();
        return true;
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
    protected void clickEnded() {
        releaseMouse();
    }

    void release() {
        String text = scale.text(value);
        if (sent.confirm(text)) {
            commit.accept(text);
        }
    }

    @Override
    protected boolean takesKeyUp(KeyPress key) {
        if (!key.isLeft() && !key.isRight()) {
            return false;
        }
        release();
        return true;
    }
}
