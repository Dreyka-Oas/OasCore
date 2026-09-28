package oas.dreyka.oascore.config;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;
import oas.dreyka.oascore.boot.text.LangFile;

public interface ModTexts {
    String ENGLISH = "en_us";

    String name(String modId);

    Map<String, String> lang(String modId, String languageCode);

    static ModTexts fromLoader() {
        return new ModTexts() {
            @Override
            public String name(String modId) {
                return FabricLoader.getInstance().getModContainer(modId)
                    .map(mod -> mod.getMetadata().getName())
                    .orElse(modId);
            }

            @Override
            public Map<String, String> lang(String modId, String languageCode) {
                Map<String, String> merged = new HashMap<>(read(modId, ENGLISH));
                merged.putAll(read(modId, languageCode));
                return merged;
            }
        };
    }

    private static Map<String, String> read(String modId, String languageCode) {
        return FabricLoader.getInstance().getModContainer(modId)
            .flatMap(mod -> mod.findPath("assets/" + modId + "/lang/" + languageCode + ".json"))
            .map((Path file) -> LangFile.read(file))
            .orElse(Map.of());
    }
}
