package oas.dreyka.oascore.client.screen.widget.popup.grid;

import java.util.Optional;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.client.screen.ScreenTexts;

/** What the last click was answered: nothing when accepted, else why not. */
record GridAnswer(Component message, Optional<Refusal> refusal) {
    static final GridAnswer NONE = new GridAnswer(CommonComponents.EMPTY, Optional.empty());

    static GridAnswer of(boolean accepted, Optional<Refusal> reason) {
        return accepted ? NONE : new GridAnswer(ScreenTexts.entryMessage(reason), reason);
    }
}
