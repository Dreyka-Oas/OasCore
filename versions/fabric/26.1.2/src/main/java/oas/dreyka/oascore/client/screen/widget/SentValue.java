package oas.dreyka.oascore.client.screen.widget;

import java.util.Optional;

public final class SentValue {
    private String shown = "";
    private Optional<String> sent = Optional.empty();

    public void show(String text) {
        shown = text;
        sent = Optional.empty();
    }

    public boolean send(String text) {
        if (text.equals(shown) || sent.filter(text::equals).isPresent()) {
            return false;
        }
        sent = Optional.of(text);
        return true;
    }
}
