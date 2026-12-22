package oas.dreyka.oascore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/** Checks that each build plugin has one exact version. */
class PinnedBuildTest {
    private static final Pattern VERSION = Pattern.compile("version '([^']+)'");

    @Test
    void everyBuildPluginHasOneExactVersion() throws IOException {
        Path root = Path.of("").toAbsolutePath();
        while (!Files.exists(root.resolve("settings.gradle"))) {
            root = root.getParent();
        }
        List<String> versions = VERSION.matcher(Files.readString(root.resolve("settings.gradle"))).results()
            .map(found -> found.group(1)).toList();

        assertFalse(versions.isEmpty());
        assertEquals(List.of(), versions.stream().filter(version -> !version.matches("\\d+(\\.\\d+)+")).toList());
    }
}
