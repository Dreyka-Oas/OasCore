package oas.dreyka.oascore.config.fixture;

import java.nio.charset.StandardCharsets;

/** Files with bytes that are not UTF-8. */
public final class RawBytes {
    private RawBytes() {
    }

    /** UTF-8 text with one raw byte between its two halves, the way an old editor saves an accent. */
    public static byte[] around(String before, int rawByte, String after) {
        return joined(joined(before.getBytes(StandardCharsets.UTF_8), new byte[] {(byte) rawByte}),
            after.getBytes(StandardCharsets.UTF_8));
    }

    public static byte[] joined(byte[] first, byte[] second) {
        byte[] content = new byte[first.length + second.length];
        System.arraycopy(first, 0, content, 0, first.length);
        System.arraycopy(second, 0, content, first.length, second.length);
        return content;
    }
}
