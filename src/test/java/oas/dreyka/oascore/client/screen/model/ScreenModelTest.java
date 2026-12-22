package oas.dreyka.oascore.client.screen.model;

import static oas.dreyka.oascore.client.screen.model.TestModels.choice;
import static oas.dreyka.oascore.client.screen.model.TestModels.DISPLAY;
import static oas.dreyka.oascore.client.screen.model.TestModels.display;
import static oas.dreyka.oascore.client.screen.model.TestModels.line;
import static oas.dreyka.oascore.client.screen.model.TestModels.mod;
import static oas.dreyka.oascore.client.screen.model.TestModels.number;
import static oas.dreyka.oascore.client.screen.model.TestModels.rule;
import static oas.dreyka.oascore.client.screen.model.TestModels.RULES;
import static oas.dreyka.oascore.client.screen.model.TestModels.text;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.time.Duration;
import java.util.List;
import java.util.Set;
import oas.dreyka.oascore.client.screen.widget.SliderScale;
import oas.dreyka.oascore.config.fixture.GameBoot;
import oas.dreyka.oascore.config.sync.payload.schema.OptionSchema;
import oas.dreyka.oascore.config.sync.payload.RulesSchemaPayload;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static oas.dreyka.oascore.config.sync.payload.schema.TestSchemas.keys;
import static oas.dreyka.oascore.config.sync.payload.schema.TestSchemas.textList;

/** Checks which settings the screen shows and where their edits go. */
class ScreenModelTest {
    @BeforeAll
    static void bootstrap() {
        GameBoot.start();
    }

    @Test
    void modsAreSortedByNameAndRulesComeBeforeDisplay() {
        ScreenModel model = ScreenModel.local(
            List.of(mod("zeta", "Zeta", rule("speed")), mod("alpha", "alpha tools", rule("range"))),
            List.of(mod("zeta", "Zeta", display("glow")), mod("beta", "Beta", display("tint"))), RULES, DISPLAY);

        assertEquals(List.of("alpha", "beta", "zeta"), model.modIds());
        assertEquals(List.of("speed", "glow"), keys(model.options("zeta")));
        assertEquals("alpha tools", model.modName("alpha"));
    }

    @Test
    void twoLinesThatAreEachOthersParentDoNotHangTheScreen() {
        OptionSchema first = line("first", "second");
        ScreenModel model = ScreenModel.local(List.of(mod("loop", "Loop", first, line("second", "first"))), List.of(), RULES, DISPLAY);

        assertEquals(Set.of(), assertTimeoutPreemptively(Duration.ofSeconds(5), () -> model.inheritedFlags("loop", first)));
    }

    @Test
    void eachOptionGoesToTheEditorOfItsSide() {
        ScreenModel model = ScreenModel.local(List.of(), List.of(), RULES, DISPLAY);

        assertSame(RULES, model.editorFor(rule("speed")));
        assertSame(DISPLAY, model.editorFor(display("glow")));
    }

    @Test
    void theServerAnswerBringsItsRulesAndItsOwnMods() {
        ScreenModel model = ScreenModel.awaitingServer(List.of(mod("zeta", "Zeta", display("glow"))), RULES, DISPLAY);
        assertEquals(ScreenModel.State.WAITING, model.state());
        assertEquals(List.of("glow"), keys(model.options("zeta")));

        model.acceptServer(new RulesSchemaPayload(true,
            List.of(mod("zeta", "Zeta", rule("speed")), mod("server", "Server only", rule("cap")))));

        assertEquals(ScreenModel.State.SERVER, model.state());
        assertEquals(List.of("server", "zeta"), model.modIds());
        assertEquals(List.of("speed", "glow"), keys(model.options("zeta")));
    }

    @Test
    void withoutTheRightOnlyDisplaySettingsRemain() {
        ScreenModel model = ScreenModel.awaitingServer(List.of(mod("zeta", "Zeta", display("glow"))), RULES, DISPLAY);

        model.acceptServer(new RulesSchemaPayload(false, List.of()));

        assertEquals(ScreenModel.State.DISPLAY_ONLY, model.state());
        assertEquals(List.of("glow"), keys(model.options("zeta")));
    }

    @Test
    void anAcceptedValueIsWhatTheNextRowShows() {
        ScreenModel model = ScreenModel.local(List.of(mod("zeta", "Zeta", rule("speed"))), List.of(), RULES, DISPLAY);

        model.updateCurrent("zeta", rule("speed"), "7");

        assertEquals("7", model.options("zeta").get(0).currentText());
    }

    @Test
    void optionsTheScreenCannotDrawAreLeftOut() {
        ScreenModel model = ScreenModel.awaitingServer(List.of(), RULES, DISPLAY);

        model.acceptServer(new RulesSchemaPayload(true, List.of(mod("zeta", "Zeta",
            number("good", "48", "8", "256"), number("badMin", "48", "eight", "256"), number("badCurrent", "x", "8", "256"),
            number("tinyStep", "1E-999999999", "0", "1"),
            choice("noChoice", List.of(), List.of()), choice("fewNames", List.of("a", "b"), List.of("A")),
            text("negativeLength", -1), text("noLength", 0)))));

        assertEquals(List.of("good"), keys(model.options("zeta")));
        model.options("zeta").stream().filter(SliderScale::fits).forEach(option ->
            assertDoesNotThrow(() -> SliderScale.of(option).text(SliderScale.of(option).fraction(option.currentText()))));
    }

    @Test
    void aListIsDrawnOnEveryPathUnlessItsCapIsOutOfReach() {
        ScreenModel local = ScreenModel.local(List.of(mod("zeta", "Zeta", rule("speed"), textList("words", 64))), List.of(), RULES, DISPLAY);
        ScreenModel server = ScreenModel.awaitingServer(List.of(), RULES, DISPLAY);

        server.acceptServer(new RulesSchemaPayload(true, List.of(mod("zeta", "Zeta", rule("speed"), textList("words", 64),
            textList("huge", 100_000), textList("none", 0)))));

        assertEquals(List.of("speed", "words"), keys(local.options("zeta")));
        assertEquals(List.of("speed", "words"), keys(server.options("zeta")));
    }

    @Test
    void aServerOptionMarkedForTheComputerStillEditsAsARule() {
        ScreenModel model = ScreenModel.awaitingServer(List.of(), RULES, DISPLAY);

        model.acceptServer(new RulesSchemaPayload(true, List.of(mod("zeta", "Zeta", display("speed")))));

        OptionSchema sent = model.options("zeta").get(0);
        assertEquals(false, sent.display());
        assertSame(RULES, model.editorFor(sent));
    }

    @Test
    void anAcceptedValueChangesOnlyTheSideItCameFrom() {
        ScreenModel model = ScreenModel.local(List.of(mod("zeta", "Zeta", rule("glow"))),
            List.of(mod("zeta", "Zeta", display("glow"))), RULES, DISPLAY);

        model.updateCurrent("zeta", display("glow"), "7");

        assertEquals(List.of("1", "7"), model.options("zeta").stream().map(OptionSchema::currentText).toList());
    }
}
