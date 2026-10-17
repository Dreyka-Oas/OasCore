package oas.dreyka.oascore.client.screen.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import oas.dreyka.oascore.config.storage.LogLines;
import oas.dreyka.oascore.config.sync.payload.ModSchema;
import oas.dreyka.oascore.config.sync.payload.OptionSchema;
import org.junit.jupiter.api.Test;

class LeftOutWarningTest {
    @Test
    void aLocalOptionTheScreenCannotDrawIsReportedOnceWithoutBlamingTheServer() {
        ModSchema mod = withEmptyChoice("localSound", true);

        List<String> warnings = leftOut(() -> {
            for (int open = 0; open < 3; open++) {
                ScreenModel.local(List.of(), List.of(mod), (modId, key, text, done) -> { }, (modId, key, text, done) -> { });
            }
        }, "localSound");

        assertEquals(List.of("demo option localSound is left out of the settings screen, the screen cannot draw it"),
            warnings);
    }

    @Test
    void aServerRuleTheScreenCannotDrawIsReportedOnceAsComingFromTheServer() {
        ModSchema mod = withEmptyChoice("serverSound", false);

        List<String> warnings = leftOut(() -> {
            for (int answer = 0; answer < 3; answer++) {
                DrawableOptions.keep(mod);
            }
        }, "serverSound");

        assertEquals(List.of("demo option serverSound from the server is left out of the settings screen, "
            + "the screen cannot draw it"), warnings);
    }

    @Test
    void aLocalOptionAndARuleSharingAKeyAreEachReported() {
        ModSchema local = withEmptyChoice("twinSound", true);
        ModSchema rule = withEmptyChoice("twinSound", false);

        List<String> warnings = leftOut(() -> {
            ScreenModel.local(List.of(), List.of(local), (modId, key, text, done) -> { }, (modId, key, text, done) -> { });
            DrawableOptions.keep(rule);
        }, "twinSound");

        assertEquals(List.of("demo option twinSound is left out of the settings screen, the screen cannot draw it",
            "demo option twinSound from the server is left out of the settings screen, the screen cannot draw it"), warnings);
    }

    private static List<String> leftOut(Runnable opens, String key) {
        try (LogLines log = new LogLines()) {
            opens.run();
            return log.startingWith("demo option " + key + " ");
        }
    }

    private static ModSchema withEmptyChoice(String key, boolean display) {
        OptionSchema option = new OptionSchema(key, "general", "General", display, OptionSchema.Kind.CHOICE, "Sound", "",
            "harp", "harp", "", "", 0, List.of(), List.of());
        return new ModSchema("demo", "Demo", List.of(option));
    }
}
