package oas.dreyka.oascore.client.view;

/** Tells double clicks apart, the game does it itself from 1.21.9. */
final class OldClicks {
    private static final long DOUBLE_CLICK_NANOS = 250_000_000;

    private static int lastButton = -1;
    private static long lastTime;
    private static boolean doubled;

    private OldClicks() {
    }

    static void next(int button) {
        long now = System.nanoTime();
        doubled = !doubled && button == lastButton && now - lastTime < DOUBLE_CLICK_NANOS;
        lastButton = button;
        lastTime = now;
    }

    static boolean doubled() {
        return doubled;
    }
}
