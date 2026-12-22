package oas.dreyka.oascore.boot.text;

import java.util.Locale;
import java.util.Map;
import oas.dreyka.oascore.config.LangFile;

/** The texts shown before the game has loaded its languages, in French or English. */
public final class BootText {
    public static final String ENGLISH = "en_us";
    public static final String FRENCH = "fr_fr";

    private final String languageCode;
    private final Map<String, String> templates;

    private BootText(String languageCode) {
        this.languageCode = languageCode;
        this.templates = LangFile.read(languageCode);
    }

    public static BootText forLanguage(String gameLanguage) {
        return new BootText(gameLanguage != null && gameLanguage.startsWith("fr_") ? FRENCH : ENGLISH);
    }

    public static BootText english() {
        return new BootText(ENGLISH);
    }

    public String languageCode() {
        return languageCode;
    }

    public String template(String key) {
        return templates.getOrDefault(key, key);
    }

    public String format(String key, Object... args) {
        return String.format(Locale.ROOT, template(key), args);
    }
}
