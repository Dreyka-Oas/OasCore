package oas.dreyka.oascore.config.io;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.DemoSettings;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigFileWriterTest {
    @TempDir
    Path folder;

    @Test
    void rulesAreWrittenByCategoryInDeclarationOrder() {
        assertEquals("""
            {
              "general": {
                "enabled": true,
                "sleepDistance": 48,
                "wakeChance": 0.25,
                "sendMode": "grouped"
              },
              "limits": {
                "maxSleepers": 64,
                "nameTag": "Sleepy"
              }
            }
            """, ConfigFileWriter.render(DemoSettings.standalone().settings, Side.RULES));
    }

    @Test
    void displaySettingsGoToTheirOwnFile() {
        assertEquals("""
            {
              "display": {
                "showParticles": true
              }
            }
            """, ConfigFileWriter.render(DemoSettings.standalone().settings, Side.DISPLAY));
    }

    @Test
    void writingReplacesTheWholeFileAndLeavesNoTemporaryFile() throws IOException {
        Path file = folder.resolve("demo").resolve("demo.json");
        ConfigFileWriter.write(file, "{\"a\": 1}\n");
        ConfigFileWriter.write(file, "{}\n");
        assertEquals("{}\n", Files.readString(file));
        try (Stream<Path> files = Files.list(file.getParent())) {
            assertEquals(List.of(file), files.toList());
        }
    }
}
