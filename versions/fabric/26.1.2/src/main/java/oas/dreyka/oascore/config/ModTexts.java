package oas.dreyka.oascore.config;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.UnaryOperator;
import net.fabricmc.loader.api.FabricLoader;
import oas.dreyka.oascore.boot.text.LangFile;

public interface ModTexts {
    String ENGLISH = "en_us";

    String name(String modId);

    Map<String, String> lang(String modId, String languageCode);

    static ModTexts fromLoader() {
        return fromFiles(
            modId -> FabricLoader.getInstance().getModContainer(modId)
                .map(mod -> mod.getMetadata().getName())
                .orElse(modId),
            (modId, path) -> FabricLoader.getInstance().getModContainer(modId).flatMap(mod -> mod.findPath(path)));
    }

    static ModTexts fromFiles(UnaryOperator<String> names, BiFunction<String, String, Optional<Path>> files) {
        return new ModTexts() {
            @Override
            public String name(String modId) {
                return names.apply(modId);
            }

            @Override
            public Map<String, String> lang(String modId, String languageCode) {
                Map<String, String> merged = new HashMap<>(read(files, modId, ENGLISH));
                merged.putAll(read(files, modId, plainCode(languageCode)));
                return merged;
            }
        };
    }

    private static String plainCode(String languageCode) {
        return languageCode.matches("[a-z0-9_]{1,16}") ? languageCode : ENGLISH;
    }

    private static Map<String, String> read(BiFunction<String, String, Optional<Path>> files, String modId,
                                            String languageCode) {
        return files.apply(modId, "assets/" + modId + "/lang/" + languageCode + ".json")
            .map(LangFile::read)
            .orElse(Map.of());
    }
}
