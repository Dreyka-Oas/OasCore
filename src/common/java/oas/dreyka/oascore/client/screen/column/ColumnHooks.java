package oas.dreyka.oascore.client.screen.column;

import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.ToIntFunction;

/** How the mod column measures text, what a click on a mod or a category does, and which section the list shows. */
public record ColumnHooks(ToIntFunction<String> measure, Consumer<String> onMod, BiConsumer<String, String> onCategory,
                          BiPredicate<String, String> inView) {
}
