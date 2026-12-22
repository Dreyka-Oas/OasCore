package oas.dreyka.oascore.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Checks which language file the texts of a mod come from. */
class ModTextsTest {
    private static final String KEY = "demo.config.enabled";

    @TempDir
    Path jar;

    private final List<String> opened = new ArrayList<>();
    private ModTexts texts;

    @BeforeEach
    void writeLangFiles() throws IOException {
        Path lang = Files.createDirectories(jar.resolve("main/assets/demo/lang"));
        Files.writeString(lang.resolve("en_us.json"), "{\"" + KEY + "\": \"Enabled\"}");
        Files.writeString(lang.resolve("fr_fr.json"), "{\"" + KEY + "\": \"Actif\"}");
        Files.writeString(jar.resolve("main/assets/fabric.mod.json"), "{\"" + KEY + "\": \"Outside the lang folder\"}");
        Path upperCaseLang = Files.createDirectories(jar.resolve("upper/assets/demo/lang"));
        Files.writeString(upperCaseLang.resolve("FR_FR.json"), "{\"" + KEY + "\": \"Upper case file\"}");
        List<Path> roots = List.of(jar.resolve("main"), jar.resolve("upper"));
        texts = ModTexts.fromFiles(modId -> "Demo", (modId, path) -> {
            opened.add(path);
            return roots.stream()
                .map(root -> root.resolve(path))
                .filter(Files::exists)
                .findFirst()
                .map(ModTextsTest::open);
        });
    }

    private static InputStream open(Path file) {
        try {
            return Files.newInputStream(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Test
    void aLanguageCodeThatIsNotAPlainNameReadsEnglish() {
        assertEquals("Enabled", texts.lang("demo", "../../fabric.mod").get(KEY));
        assertEquals("Enabled", texts.lang("demo", "fr\u0000fr").get(KEY));
        assertEquals("Enabled", texts.lang("demo", "FR_FR").get(KEY));
    }

    @Test
    void englishIsReadOnceForAnEnglishPlayer() {
        assertEquals("Enabled", texts.lang("demo", "en_us").get(KEY));
        assertEquals(List.of("assets/demo/lang/en_us.json"), opened);
    }

    @Test
    void aPlainLanguageCodeStillReadsItsFile() {
        assertEquals("Actif", texts.lang("demo", "fr_fr").get(KEY));
    }
}
