package oas.dreyka.oascore.client.view;

import java.util.function.Supplier;
import net.minecraft.network.chat.Component;

/** What a button does when pressed and what the narrator reads for it. */
public record ButtonPress(Runnable action, Supplier<Component> narration) {
    public static ButtonPress readingItsMessage(Component message, Runnable action) {
        return new ButtonPress(action, () -> message);
    }
}
