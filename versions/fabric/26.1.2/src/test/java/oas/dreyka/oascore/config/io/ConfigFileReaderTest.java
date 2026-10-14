package oas.dreyka.oascore.config.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import oas.dreyka.oascore.api.OptionGroup;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.api.TestOptions;
import oas.dreyka.oascore.api.option.list.IdKind;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.fixture.DemoSettings;
import oas.dreyka.oascore.config.io.ConfigFileReader.Outcome;
import oas.dreyka.oascore.config.io.ConfigFileReader.Status;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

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
    void aLatinOneByteInATextValueKeepsTheRestOfTheFile() throws IOException {
        byte[] prefix = "{\"limits\": {\"nameTag\": \"Caf".getBytes(StandardCharsets.UTF_8);
        byte[] suffix = "\"}, \"general\": {\"enabled\": false}}".getBytes(StandardCharsets.UTF_8);
        byte[] content = new byte[prefix.length + 1 + suffix.length];
        System.arraycopy(prefix, 0, content, 0, prefix.length);
        content[prefix.length] = (byte) 0xE9;
        System.arraycopy(suffix, 0, content, prefix.length + 1, suffix.length);
        Path file = folder.resolve("demo.json");
        Files.write(file, content);
        Outcome outcome = ConfigFileReader.read(file, demo.settings, Side.RULES);
        assertEquals(Status.READ, outcome.status());
        assertEquals(false, values(outcome).get("enabled"));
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
        String detail = read("{\n  \"general\": {\n    \"enabled\": true\n    \"sleepDistance\": 100\n  }\n}").report().problems().getFirst().detail();
        assertTrue(detail.matches("it is not valid JSON near line 4, column \\d+.*"), detail);
        assertFalse(detail.contains("Exception") || detail.contains("http") || detail.contains("$"), detail);
    }

    @Test
    void aHandEditedListKeepsItsValidEntriesAndReportsTheRest() throws IOException {
        ModSettings settings = new ModSettings("demo");
        TestOptions.wrap(settings).rules("general").idList("blocks", IdKind.BLOCK, List.of());
        Path file = folder.resolve("demo.json");
        Files.writeString(file, "{\"general\": {\"blocks\": [\"stone\", \"Bad Id\", \"create:gear\", \"stone\"]}}");
        Outcome outcome = ConfigFileReader.read(file, settings, Side.RULES);
        assertEquals(Map.of("blocks", List.of("minecraft:stone", "create:gear")), values(outcome));
        assertEquals(List.of("DROPPED_LIST_ENTRY blocks [\"minecraft:stone\",\"create:gear\"]"), problems(outcome));
    }

    @Test
    void anEntryOfTheWrongTypeIsDroppedAndTheOthersKept() throws IOException {
        ModSettings settings = new ModSettings("demo");
        OptionGroup general = TestOptions.wrap(settings).rules("general");
        general.idList("blocks", IdKind.BLOCK, List.of());
        general.integerList("levels", List.of(), 0, 10);
        Path file = folder.resolve("demo.json");
        Files.writeString(file, "{\"general\": {\"blocks\": [\"stone\", 5, \"create:gear\"], \"levels\": [1, \"x\", 3]}}");
        Outcome outcome = ConfigFileReader.read(file, settings, Side.RULES);
        assertEquals(Map.of("blocks", List.of("minecraft:stone", "create:gear"), "levels", List.of(1, 3)), values(outcome));
        assertEquals(List.of("DROPPED_LIST_ENTRY blocks [\"minecraft:stone\",\"create:gear\"]", "DROPPED_LIST_ENTRY levels [1,3]"),
            problems(outcome));
    }

    @Test
    void aListOfTheWrongTypeNamesWhatWasExpected() throws IOException {
        ModSettings settings = new ModSettings("demo");
        TestOptions.wrap(settings).rules("general").integerList("levels", List.of(), 0, 10);
        Path file = folder.resolve("demo.json");
        Files.writeString(file, "{\"general\": {\"levels\": 3}}");
        assertEquals(List.of("WRONG_TYPE levels a list of whole numbers"), problems(ConfigFileReader.read(file, settings, Side.RULES)));
    }

    @Test
    void utf16FileIsReadInPlace() throws IOException {
        Outcome outcome = readWithMark(new byte[] {(byte) 0xFF, (byte) 0xFE}, StandardCharsets.UTF_16LE);
        assertEquals(Map.of("sleepDistance", 100, "nameTag", "Café"), values(outcome));
        assertEquals(List.of("READ_AS_UTF_16"), problems(outcome));
    }

    @Test
    void utf16BigEndianFileIsReadInPlace() throws IOException {
        Outcome outcome = readWithMark(new byte[] {(byte) 0xFE, (byte) 0xFF}, StandardCharsets.UTF_16BE);
        assertEquals(Map.of("sleepDistance", 100, "nameTag", "Café"), values(outcome));
        assertEquals(List.of("READ_AS_UTF_16"), problems(outcome));
    }

    @Test
    void aFolderInPlaceOfTheFileIsToldApart() throws IOException {
        Path file = Files.createDirectory(folder.resolve("demo.json"));
        Outcome outcome = ConfigFileReader.read(file, demo.settings, Side.RULES);
        assertEquals(Status.FOLDER, outcome.status());
        assertEquals(List.of("FOLDER_IN_PLACE"), problems(outcome));
    }

    private Outcome readWithMark(byte[] mark, Charset charset) throws IOException {
        byte[] text = "{\"general\": {\"sleepDistance\": 100}, \"nameTag\": \"Café\"}".getBytes(charset);
        byte[] content = new byte[mark.length + text.length];
        System.arraycopy(mark, 0, content, 0, mark.length);
        System.arraycopy(text, 0, content, mark.length, text.length);
        Path file = folder.resolve("demo.json");
        Files.write(file, content);
        return ConfigFileReader.read(file, demo.settings, Side.RULES);
    }

    private Outcome read(String json) throws IOException {
        Path file = folder.resolve("demo.json");
        Files.writeString(file, json);
        return ConfigFileReader.read(file, demo.settings, Side.RULES);
    }

    private static Map<String, Object> values(Outcome outcome) {
        Map<String, Object> values = new LinkedHashMap<>();
        outcome.found().forEach(found -> values.put(found.setting().key(), found.value()));
        return values;
    }

    private static List<String> problems(Outcome outcome) {
        return outcome.report().problems().stream()
            .map(problem -> String.join(" ", Stream.of(problem.kind().name(), problem.key(), problem.detail())
                .filter(part -> !part.isEmpty())
                .toList()))
            .toList();
    }
}
