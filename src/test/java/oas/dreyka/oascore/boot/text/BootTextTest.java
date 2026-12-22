package oas.dreyka.oascore.boot.text;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.loader.api.Version;
import oas.dreyka.oascore.boot.report.InstallProblem.Kind;
import oas.dreyka.oascore.boot.report.InstallProblem.Minimum;
import oas.dreyka.oascore.boot.report.InstallProblem;
import oas.dreyka.oascore.config.LangFile;
import org.junit.jupiter.api.Test;

/** Checks the texts shown before the game starts, in both languages. */
class BootTextTest {
    @Test
    void everyFrenchVariantReadsFrench() {
        assertEquals("fr_fr", BootText.forLanguage("fr_ca").languageCode());
        assertEquals("fr_fr", BootText.forLanguage("fr_fr").languageCode());
    }

    @Test
    void anyOtherLanguageReadsEnglish() {
        assertEquals("en_us", BootText.forLanguage("de_de").languageCode());
        assertEquals("en_us", BootText.forLanguage(null).languageCode());
    }

    @Test
    void bothLanguageFilesHoldTheSameKeys() {
        assertEquals(LangFile.read("en_us").keySet(), LangFile.read("fr_fr").keySet());
    }

    @Test
    void everyBootKeyIsWrittenInBothLanguages() throws IllegalAccessException {
        Map<String, String> english = LangFile.read("en_us");
        Map<String, String> french = LangFile.read("fr_fr");
        List<String> keys = new ArrayList<>();
        for (Field field : BootKeys.class.getFields()) {
            if (Modifier.isStatic(field.getModifiers()) && field.getType() == String.class) {
                keys.add((String) field.get(null));
            }
        }
        assertEquals(17, keys.size());
        keys.forEach(key -> assertTrue(english.containsKey(key) && french.containsKey(key), key));
    }

    @Test
    void versionsLineReadsInFrench() throws Exception {
        InstallProblem problem = new InstallProblem("api", "API", Kind.TOO_OLD, Optional.of(Version.parse("1.0.0")),
            Optional.of(new Minimum(Version.parse("2.0.0"), false)), List.of("A"), List.of(), "https://example.org");
        assertEquals("Version installée : 1.0.0, version minimale : 2.0.0",
            ProblemText.versions(problem).orElseThrow().format(BootText.forLanguage("fr_fr")));
    }

    @Test
    void strictMinimumShowsItsSign() throws Exception {
        InstallProblem problem = new InstallProblem("api", "API", Kind.MISSING, Optional.empty(),
            Optional.of(new Minimum(Version.parse("2.0.0"), true)), List.of("A"), List.of(), "https://example.org");
        assertEquals("Minimum version: > 2.0.0", ProblemText.versions(problem).orElseThrow().format(BootText.english()));
    }

    @Test
    void downloadNarrationNamesTheApi() {
        assertEquals("Download Fabric API", BootText.english().format(BootKeys.DOWNLOAD_NARRATION, "Fabric API"));
        assertEquals("Télécharger Fabric API", BootText.forLanguage("fr_fr").format(BootKeys.DOWNLOAD_NARRATION, "Fabric API"));
    }
}
