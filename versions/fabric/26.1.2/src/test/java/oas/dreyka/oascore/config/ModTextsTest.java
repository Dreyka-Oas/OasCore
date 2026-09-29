package oas.dreyka.oascore.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ModTextsTest {
    private static final String KEY = "demo.config.enabled";

    @TempDir
    Path jar;

    private ModTexts texts;

    @BeforeEach
    void writeLangFiles() throws IOException {
        Path lang = Files.createDirectories(jar.resolve("assets/demo/lang"));
        Files.writeString(lang.resolve("en_us.json"), "{\"" + KEY + "\": \"Enabled\"}");
        Files.writeString(lang.resolve("fr_fr.json"), "{\"" + KEY + "\": \"Actif\"}");
        Files.writeString(lang.resolve("FR_FR.json"), "{\"" + KEY + "\": \"Upper case file\"}");
        Files.writeString(jar.resolve("assets/fabric.mod.json"), "{\"" + KEY + "\": \"Outside the lang folder\"}");
        texts = ModTexts.fromFiles(modId -> "Demo", (modId, path) -> {
            Path file = jar.resolve(path);
            return Files.exists(file) ? Optional.of(file) : Optional.empty();
        });
    }

    @Test
    void aLanguageCodeThatIsNotAPlainNameReadsEnglish() {
        assertEquals("Enabled", texts.lang("demo", "../../fabric.mod").get(KEY));
        assertEquals("Enabled", texts.lang("demo", "fr\u0000fr").get(KEY));
        assertEquals("Enabled", texts.lang("demo", "FR_FR").get(KEY));
    }

    @Test
    void aPlainLanguageCodeStillReadsItsFile() {
        assertEquals("Actif", texts.lang("demo", "fr_fr").get(KEY));
    }
}
