package oas.dreyka.oascore.config.io.read;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.fixture.settings.DemoSettings;
import oas.dreyka.oascore.config.io.read.ConfigFileReader.Outcome;
import oas.dreyka.oascore.config.io.read.ConfigFileReader.Status;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static oas.dreyka.oascore.config.io.read.ReadOutcomes.problems;
import static oas.dreyka.oascore.config.io.read.ReadOutcomes.values;

/** Checks what is read, repaired and reported in a settings file. */
class ConfigFileReaderTest {
    @TempDir
    Path folder;

    private final DemoSettings demo = DemoSettings.standalone();

    @Test
    void anAbsentFileIsReportedAsAbsent() {
        assertEquals(Status.ABSENT, ConfigFileReader.read(folder.resolve("demo.json"), demo.settings, Side.RULES).status());
    }

    @Test
    void valuesAreReadFromTheirCategoryOrFromTheTop() throws IOException {
        Outcome outcome = read("{\"general\": {\"sleepDistance\": 100, \"sendMode\": \"single\"}, \"nameTag\": \"Zzz\"}");
        assertEquals(Status.READ, outcome.status());
        assertEquals(Map.of("sleepDistance", 100, "sendMode", DemoSettings.Mode.SINGLE, "nameTag", "Zzz"), values(outcome));
        assertEquals(List.of(), problems(outcome));
    }

    @Test
    void aTypoOfTwoLettersAtMostIsRepaired() throws IOException {
        Outcome outcome = read("{\"general\": {\"sleepDistanse\": 100}}");
        assertEquals(Map.of("sleepDistance", 100), values(outcome));
        assertEquals(List.of("REPAIRED_KEY sleepDistanse sleepDistance"), problems(outcome));
    }

    @Test
    void aRenamedOptionReadsItsFormerKey() throws IOException {
        Outcome outcome = read("{\"limits\": {\"sleeperCap\": 100}}");
        assertEquals(Map.of("maxSleepers", 100), values(outcome));
        assertEquals(List.of("REPAIRED_KEY sleeperCap maxSleepers"), problems(outcome));
    }

    @Test
    void twoTyposConvergingOnOneOptionAreLeftOut() throws IOException {
        Outcome outcome = read("{\"limits\": {\"maxSleeper\": 100, \"maxSleeperz\": 200}, \"enabled\": false}");
        assertEquals(Map.of("enabled", false), values(outcome));
        assertEquals(List.of("AMBIGUOUS_KEY maxSleeper maxSleepers", "AMBIGUOUS_KEY maxSleeperz maxSleepers"), problems(outcome));
    }

    @Test
    void aNameFarFromEveryOptionIsReportedWithTheClosestOne() throws IOException {
        Outcome outcome = read("{\"general\": {\"sleepDist\": 100, \"zzz\": 1, \"enabled\": false}}");
        assertEquals(List.of("UNKNOWN_KEY sleepDist sleepDistance", "UNKNOWN_KEY zzz"), problems(outcome));
    }

    @Test
    void aValueOfTheWrongTypeIsLeftOut() throws IOException {
        Outcome outcome = read("{\"general\": {\"enabled\": \"yes\", \"sleepDistance\": 100}}");
        assertEquals(Map.of("sleepDistance", 100), values(outcome));
        assertEquals(List.of("WRONG_TYPE enabled true or false"), problems(outcome));
    }

    @Test
    void aValueOutOfBoundsIsClamped() throws IOException {
        Outcome outcome = read("{\"general\": {\"sleepDistance\": 999}}");
        assertEquals(Map.of("sleepDistance", 256), values(outcome));
        assertEquals(List.of("OUT_OF_BOUNDS sleepDistance 256"), problems(outcome));
    }

    @Test
    void brokenJsonIsUnreadable() throws IOException {
        assertEquals(Status.UNREADABLE, read("{\"general\": {").status());
    }

    @Test
    void aFileWithoutAnyKnownOptionIsUnreadable() throws IOException {
        assertEquals(Status.UNREADABLE, read("{\"colour\": \"blue\"}").status());
    }

    @Test
    void anEmptyFileIsUnreadable() throws IOException {
        assertEquals(Status.UNREADABLE, read("").status());
    }

    @Test
    void aRootThatIsNotAnObjectIsUnreadable() throws IOException {
        assertEquals(Status.UNREADABLE, read("[]").status());
    }

    @Test
    void aNullValueIsLeftOut() throws IOException {
        Outcome outcome = read("{\"general\": {\"sleepDistance\": null, \"enabled\": true}}");
        assertEquals(Map.of("enabled", true), values(outcome));
        assertEquals(List.of("WRONG_TYPE sleepDistance a whole number"), problems(outcome));
    }

    @Test
    void aMissingCommaIsToldByLineAndColumnInPlainWords() throws IOException {
        String detail = read("{\n  \"general\": {\n    \"enabled\": true\n    \"sleepDistance\": 100\n  }\n}").report().problems().get(0).detail();
        assertTrue(detail.matches("it is not valid JSON near line 4, column \\d+.*"), detail);
        assertFalse(detail.contains("Exception") || detail.contains("http") || detail.contains("$"), detail);
    }

    @Test
    void aFolderInPlaceOfTheFileIsToldApart() throws IOException {
        Path file = Files.createDirectory(folder.resolve("demo.json"));
        Outcome outcome = ConfigFileReader.read(file, demo.settings, Side.RULES);
        assertEquals(Status.FOLDER, outcome.status());
        assertEquals(List.of("FOLDER_IN_PLACE"), problems(outcome));
    }

    private Outcome read(String json) throws IOException {
        return ReadOutcomes.read(folder, demo.settings, json);
    }
}
