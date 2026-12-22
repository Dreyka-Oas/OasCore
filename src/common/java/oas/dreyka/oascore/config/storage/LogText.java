package oas.dreyka.oascore.config.storage;

import java.util.regex.Pattern;

/** Keeps a text a player or a file wrote on one line of the log. */
public final class LogText {
    private static final Pattern CONTROL = Pattern.compile("[\\p{Cc}\\u2028\\u2029]");

    private LogText() {
    }

    public static String oneLine(String text) {
        return CONTROL.matcher(text).replaceAll(found -> String.format("\\\\u%04x", (int) found.group().charAt(0)));
    }
}
