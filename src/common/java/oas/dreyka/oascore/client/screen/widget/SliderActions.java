package oas.dreyka.oascore.client.screen.widget;

import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.LongSupplier;

/** What a slider does with a value let go, how it asks for an exact number, and the clock that spots double clicks. */
public record SliderActions(Consumer<String> commit, Runnable exactEntry, LongSupplier clock) {
    public static SliderActions of(Consumer<String> commit, Runnable exactEntry) {
        return new SliderActions(commit, exactEntry, () -> TimeUnit.NANOSECONDS.toMillis(System.nanoTime()));
    }
}
