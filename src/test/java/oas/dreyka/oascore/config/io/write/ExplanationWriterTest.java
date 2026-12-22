package oas.dreyka.oascore.config.io.write;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import oas.dreyka.oascore.api.OptionGroup;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.api.TestOptions;
import oas.dreyka.oascore.api.option.list.IdKind;
import oas.dreyka.oascore.config.LangFile;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.fixture.settings.DemoSettings;
import org.junit.jupiter.api.Test;

/** Checks the text that explains the settings. */
class ExplanationWriterTest {
    private static final Map<String, String> ENGLISH = Map.of(
        "demo.config.sleepDistance.tooltip", "How far a mob must be from every player before it falls asleep.",
        "demo.config.sendMode", "Send mode",
        "demo.category.general", "General",
        "demo.category.display", "Display");

    @Test
    void everyOptionGetsOneLineWithItsKeyTypeDefaultAndBounds() {
        String text = ExplanationWriter.render(DemoSettings.standalone().settings, List.of(Side.values()), "Demo",
            new ExplanationWriter.English(ENGLISH, LangFile.read("en_us")));
        List<String> lines = text.lines().toList();
        assertEquals("# Demo settings", lines.get(0));
        assertTrue(lines.contains("## General, in demo.json"), text);
        assertTrue(lines.contains("- `sleepDistance`: How far a mob must be from every player before it falls asleep. Whole number. Default: 48. Between 8 and 256."), text);
        assertTrue(lines.contains("- `sendMode`: Send mode. One of grouped, single. Default: grouped."), text);
        assertTrue(lines.contains("- `nameTag`: nameTag. Text, 16 characters at most. Default: Sleepy."), text);
        assertTrue(lines.contains("## limits, in demo.json"), text);
        assertTrue(lines.contains("## Display, in demo-client.json"), text);
    }

    @Test
    void aListNamesWhatItHoldsAndHowManyEntries() {
        ModSettings settings = new ModSettings("demo");
        OptionGroup general = TestOptions.wrap(settings).rules("general");
        general.idList("blocks", IdKind.BLOCK, List.of("stone"));
        general.integerList("levels", List.of(), 0, 10, 8);
        general.textList("names", List.of(), 16);
        general.decimalList("chances", List.of(), 0, 1);
        List<String> lines = ExplanationWriter.render(settings, List.of(Side.RULES), "Demo", new ExplanationWriter.English(ENGLISH, LangFile.read("en_us"))).lines().toList();
        assertTrue(lines.contains("- `blocks`: blocks. List of block ids, 64 at most. Default: [\"minecraft:stone\"]."), lines.toString());
        assertTrue(lines.contains("- `levels`: levels. List of whole numbers between 0 and 10, 8 at most. Default: []."), lines.toString());
        assertTrue(lines.contains("- `names`: names. List of texts of 16 characters at most, 64 at most. Default: []."), lines.toString());
        assertTrue(lines.contains("- `chances`: chances. List of numbers between 0 and 1, 64 at most. Default: []."), lines.toString());
    }

    @Test
    void aDecimalBoundedOnOneSideNamesThatSideOnly() {
        ModSettings settings = new ModSettings("demo");
        OptionGroup general = TestOptions.wrap(settings).rules("general");
        general.decimal("radius", 4, 0, Double.POSITIVE_INFINITY);
        general.decimal("offset", 0, Double.NEGATIVE_INFINITY, 10);
        List<String> lines = ExplanationWriter.render(settings, List.of(Side.RULES), "Demo", new ExplanationWriter.English(ENGLISH, LangFile.read("en_us"))).lines().toList();
        assertTrue(lines.contains("- `radius`: radius. Number. Default: 4. At least 0."), lines.toString());
        assertTrue(lines.contains("- `offset`: offset. Number. Default: 0. At most 10."), lines.toString());
    }
}
