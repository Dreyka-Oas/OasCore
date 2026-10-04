package oas.dreyka.oascore.client.screen.widget;

import java.util.function.Consumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

public final class CommitBox extends EditBox {
    private static final int NORMAL_COLOR = 0xFFE0E0E0;
    private static final int REFUSED_COLOR = 0xFFFF5555;

    private final Consumer<String> commit;
    private final SentValue sent = new SentValue();
    private boolean refused;
    private Runnable focusLost = () -> {
    };

    public CommitBox(Font font, Component name, int width, int maxLength, Consumer<String> commit) {
        super(font, width, 20, name);
        this.commit = commit;
        setMaxLength(maxLength);
        setResponder(text -> markRefused(false));
    }

    public void show(String text) {
        sent.show(text);
        preview(text);
    }

    public void preview(String text) {
        setValue(text);
        moveCursorToStart(false);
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
    public boolean keyPressed(KeyEvent event) {
        if (event.isConfirmation()) {
            send(sent.confirm(getValue()));
            return true;
        }
        return super.keyPressed(event);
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
