package oas.dreyka.oascore.client.screen.widget;

import java.util.function.Consumer;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.ScreenLayout;
import oas.dreyka.oascore.client.view.KeyPress;

/** A text box that sends its text on Enter or when it loses the focus, and turns red when refused. */
public final class CommitBox extends CodePointBox {
    private static final int NORMAL_COLOR = 0xFFE0E0E0;
    private static final int REFUSED_COLOR = 0xFFFF5555;

    private final Consumer<String> commit;
    private final SentValue sent = new SentValue();
    private boolean refused;
    private Runnable focusLost = () -> {
    };

    public CommitBox(Font font, Component name, int width, Consumer<String> commit) {
        super(font, width, ScreenLayout.WIDGET_HEIGHT, name);
        this.commit = commit;
        setResponder(text -> markRefused(false));
    }

    public void show(String text) {
        sent.show(text);
        preview(text);
    }

    public void preview(String text) {
        setValue(text);
        cursorToStart();
    }

    public void refuse(String current) {
        sent.refuse(current);
        markRefused(true);
    }

    public void whenFocusLost(Runnable action) {
        focusLost = action;
    }

    public boolean isRefused() {
        return refused;
    }

    @Override
    protected boolean takesKey(KeyPress key) {
        if (key.isConfirmation()) {
            send(sent.confirm(getValue()));
            return true;
        }
        return false;
    }

    @Override
    public void setFocused(boolean focused) {
        boolean leaving = isFocused() && !focused;
        if (leaving) {
            send(sent.leave(getValue()));
        }
        super.setFocused(focused);
        if (leaving) {
            focusLost.run();
        }
    }

    private void markRefused(boolean refused) {
        this.refused = refused;
        setTextColor(refused ? REFUSED_COLOR : NORMAL_COLOR);
    }

    private void send(boolean due) {
        if (due) {
            commit.accept(getValue());
        }
    }
}
