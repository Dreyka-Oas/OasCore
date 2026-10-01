package oas.dreyka.oascore.config.fixture;

import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.ModTexts;

import java.util.Map;

public final class TestTexts {
    public static final ModTexts NONE = new ModTexts() {
        @Override
        public String name(String modId) {
            return "Demo";
        }

        @Override
        public Map<String, String> lang(String modId, String languageCode) {
            return Map.of();
        }
    };

    private TestTexts() {
    }
}
