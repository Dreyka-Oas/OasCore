package oas.dreyka.oascore.config;

/**
 * What an edit aims at: an option, or one line of it as in "rules/minecraft:zombie".
 *
 * @param part the line, empty for the whole option
 */
public record EditKey(String option, String part) {
    private static final char SEPARATOR = '/';

    public static EditKey of(String key) {
        int end = key.indexOf(SEPARATOR);
        return end < 0 ? new EditKey(key, "") : new EditKey(key.substring(0, end), key.substring(end + 1));
    }

    public static String of(String option, String part) {
        return option + SEPARATOR + part;
    }
}
