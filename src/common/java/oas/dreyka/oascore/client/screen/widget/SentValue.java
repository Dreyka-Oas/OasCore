package oas.dreyka.oascore.client.screen.widget;

import java.util.Optional;

/** Remembers what was shown, sent and refused, so the same text is not sent twice. */
public final class SentValue {
    private String shown = "";
    private Optional<String> waiting = Optional.empty();
    private Optional<String> refused = Optional.empty();

    public void show(String text) {
        shown = text;
        waiting = Optional.empty();
        refused = Optional.empty();
    }

    public void refuse(String current) {
        shown = current;
        refused = waiting;
        waiting = Optional.empty();
    }

    public boolean confirm(String text) {
        boolean retry = refused.filter(text::equals).isPresent();
        return (retry || !text.equals(shown)) && send(text);
    }

    public boolean leave(String text) {
        return !text.equals(shown) && refused.filter(text::equals).isEmpty() && send(text);
    }

    private boolean send(String text) {
        if (waiting.filter(text::equals).isPresent()) {
            return false;
        }
        waiting = Optional.of(text);
        return true;
    }
}
