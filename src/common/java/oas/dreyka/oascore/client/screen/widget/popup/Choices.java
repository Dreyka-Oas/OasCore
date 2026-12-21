package oas.dreyka.oascore.client.screen.widget.popup;

import java.util.List;
import java.util.function.IntConsumer;
import net.minecraft.network.chat.Component;

/** The names a choice popup lists, the one chosen now, and what a pick does. */
public record Choices(List<Component> names, int selected, IntConsumer onPick) {
}
