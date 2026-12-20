package oas.dreyka.oascore.config;

// Keeps a number between two bounds. Java 17, which Minecraft 1.20.1 runs on, has no Math.clamp.
public final class Numbers {
    private Numbers() {
    }

    public static int clamp(long value, int min, int max) {
        requireOrder(min <= max, min, max);
        return (int) Math.min(max, Math.max(value, min));
    }

    public static double clamp(double value, double min, double max) {
        requireOrder(min <= max, min, max);
        return Math.min(max, Math.max(value, min));
    }

    private static void requireOrder(boolean ordered, Object min, Object max) {
        if (!ordered) {
            throw new IllegalArgumentException(min + " > " + max);
        }
    }
}
