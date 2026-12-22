package oas.dreyka.oascore.client.screen.model;

import static oas.dreyka.oascore.client.screen.model.TestModels.DISPLAY;
import static oas.dreyka.oascore.client.screen.model.TestModels.mod;
import static oas.dreyka.oascore.client.screen.model.TestModels.number;
import static oas.dreyka.oascore.client.screen.model.TestModels.RULES;
import static oas.dreyka.oascore.config.sync.payload.schema.TestSchemas.keys;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import oas.dreyka.oascore.config.fixture.GameBoot;
import oas.dreyka.oascore.config.storage.LogLines;
import oas.dreyka.oascore.config.sync.payload.schema.ModSchema;
import oas.dreyka.oascore.config.sync.payload.schema.OptionSchema;
import oas.dreyka.oascore.config.sync.payload.RulesSchemaPayload;
import oas.dreyka.oascore.config.sync.payload.schema.TestSchemas;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Checks that an option the screen cannot draw is reported once. */
class LeftOutWarningTest {
    @BeforeAll
    static void bootstrap() {
        GameBoot.start();
    }

    @Test
    void numbersWrittenInOtherDigitsAreLeftOut() {
        ScreenModel model = ScreenModel.awaitingServer(List.of(), RULES, DISPLAY);

        model.acceptServer(new RulesSchemaPayload(true, List.of(mod("zeta", "Zeta",
            number("good", "48", "8", "256"), number("arabicMax", "48", "8", "\u0662\u0665\u0666"),
            number("arabicCurrent", "\u0664\u0668", "8", "256")))));

        assertEquals(List.of("good"), keys(model.options("zeta")));
    }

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
        OptionSchema option = TestSchemas.emptyChoice(key, display);
        return new ModSchema("demo", "Demo", List.of(option));
    }
}
