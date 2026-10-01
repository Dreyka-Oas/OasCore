package oas.dreyka.oascore.config.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.boot.text.LangFile;
import oas.dreyka.oascore.config.fixture.DemoSettings;
import org.junit.jupiter.api.Test;

class ExplanationWriterTest {
    private static final Map<String, String> ENGLISH = Map.of(
        "demo.config.sleepDistance.tooltip", "How far a mob must be from every player before it falls asleep.",
        "demo.config.sendMode", "Send mode",
        "demo.category.general", "General",
        "demo.category.display", "Display");

    @Test
    void everyOptionGetsOneLineWithItsKeyTypeDefaultAndBounds() {
        String text = ExplanationWriter.render(DemoSettings.standalone().settings, List.of(Side.values()), "Demo", ENGLISH,
            LangFile.read("en_us"));
        List<String> lines = text.lines().toList();
        assertEquals("# Demo settings", lines.getFirst());
        assertTrue(lines.contains("## General, in demo.json"), text);
        assertTrue(lines.contains("- `sleepDistance`: How far a mob must be from every player before it falls asleep. Whole number. Default: 48. Between 8 and 256."), text);
        assertTrue(lines.contains("- `sendMode`: Send mode. One of grouped, single. Default: grouped."), text);
        assertTrue(lines.contains("- `nameTag`: nameTag. Text, 16 characters at most. Default: Sleepy."), text);
        assertTrue(lines.contains("## limits, in demo.json"), text);
        assertTrue(lines.contains("## Display, in demo-client.json"), text);
    }
}
