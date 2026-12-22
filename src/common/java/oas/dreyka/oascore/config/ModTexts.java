package oas.dreyka.oascore.config;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.UnaryOperator;
import oas.dreyka.oascore.platform.Platform;

/** The name and the texts of a mod in a language, with English for what is missing. */
public interface ModTexts {
    String ENGLISH = "en_us";

    static String optionKey(String modId, String key) {
        return modId + ".config." + key;
    }

    static String categoryKey(String modId, String category) {
        return modId + ".category." + category;
    }

    static String tooltipKey(String nameKey) {
        return nameKey + ".tooltip";
    }

    String name(String modId);

    Map<String, String> lang(String modId, String languageCode);

    static ModTexts fromLoader() {
        return fromFiles(Platform::modName, Platform::openFile);
    }

    static ModTexts fromFiles(UnaryOperator<String> names, BiFunction<String, String, Optional<InputStream>> files) {
        return new ModTexts() {
            @Override
            public String name(String modId) {
                return names.apply(modId);
            }

            @Override
            public Map<String, String> lang(String modId, String languageCode) {
                String code = plainCode(languageCode);
                Map<String, String> merged = new HashMap<>(read(files, modId, ENGLISH));
                if (!code.equals(ENGLISH)) {
                    merged.putAll(read(files, modId, code));
                }
                return merged;
            }
        };
    }

    private static String plainCode(String languageCode) {
        return languageCode.matches("[a-z0-9_]{1,16}") ? languageCode : ENGLISH;
    }

    private static Map<String, String> read(BiFunction<String, String, Optional<InputStream>> files, String modId,
                                            String languageCode) {
        return files.apply(modId, "assets/" + modId + "/lang/" + languageCode + ".json")
            .map(LangFile::read)
            .orElse(Map.of());
    }
}
