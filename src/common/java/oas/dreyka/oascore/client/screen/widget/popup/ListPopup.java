package oas.dreyka.oascore.client.screen.widget.popup;

import java.util.Optional;
import oas.dreyka.oascore.api.option.Refusal;

/** A popup that changes the entries of a list, and is told what became of each change it sent. */
public interface ListPopup extends Popup {
    void keepPlace(Popup previous);

    void answered(boolean accepted, Optional<Refusal> reason);
}
