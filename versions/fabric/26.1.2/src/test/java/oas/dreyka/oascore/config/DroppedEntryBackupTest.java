package oas.dreyka.oascore.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import oas.dreyka.oascore.api.TestOptions;
import oas.dreyka.oascore.api.option.list.IdKind;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DroppedEntryBackupTest {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-09-28T10:00:00Z"), ZoneOffset.UTC);
    private static final ModTexts TEXTS = new ModTexts() {
        @Override
        public String name(String modId) {
            return "Demo";
        }

        @Override
        public Map<String, String> lang(String modId, String languageCode) {
            return Map.of();
        }
    };

    @TempDir
    Path oasRoot;

    @Test
    void malformedListEntryIsCopiedBeforeSave() throws IOException {
        ConfigRegistry registry = new ConfigRegistry(oasRoot, true, CLOCK, TEXTS);
        TestOptions.wrap(registry.define("demo")).rules("general").idList("blocks", IdKind.BLOCK, List.of());
        String original = "{\"general\": {\"blocks\": [\"stone\", \"Bad Id\"]}}";
        Path file = Files.createDirectories(oasRoot.resolve("demo")).resolve("demo.json");
        Files.writeString(file, original);
        registry.register("demo");
        assertFalse(Files.readString(file).contains("Bad Id"));
        assertEquals(original, Files.readString(oasRoot.resolve("demo/backup/demo-20260928-100000-000.json")));
    }
}
