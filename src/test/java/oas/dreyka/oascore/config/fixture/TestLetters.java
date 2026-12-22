package oas.dreyka.oascore.config.fixture;

/** Heavy texts for the tests of packets. */
public final class TestLetters {
    public static final String OUTSIDE_THE_BASIC_PLANE = Character.toString(0x1F600);
    /** A text that weighs three bytes per letter on the wire, long enough to fill a packet quickly. */
    public static final String HEAVY_TEXT = "\u4e00".repeat(8_000);

    private TestLetters() {
    }
}
