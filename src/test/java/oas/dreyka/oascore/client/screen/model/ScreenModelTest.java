package oas.dreyka.oascore.client.screen.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import oas.dreyka.oascore.api.option.FlagLine;
import oas.dreyka.oascore.api.option.list.ListFlavour;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import oas.dreyka.oascore.client.screen.widget.SliderScale;
import oas.dreyka.oascore.client.sync.SettingEditor;
import oas.dreyka.oascore.config.sync.payload.ModSchema;
import oas.dreyka.oascore.config.sync.payload.OptionSchema;
import oas.dreyka.oascore.config.sync.payload.RulesSchemaPayload;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class ScreenModelTest {
    static final SettingEditor RULES = (modId, key, text, done) -> {
    };
    static final SettingEditor DISPLAY = (modId, key, text, done) -> {
    };

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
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
    void numbersWrittenInOtherDigitsAreLeftOut() {
        ScreenModel model = ScreenModel.awaitingServer(List.of(), RULES, DISPLAY);

        model.acceptServer(new RulesSchemaPayload(true, List.of(mod("zeta", "Zeta",
            number("good", "48", "8", "256"), number("arabicMax", "48", "8", "\u0662\u0665\u0666"),
            number("arabicCurrent", "\u0664\u0668", "8", "256")))));

        assertEquals(List.of("good"), keys(model.options("zeta")));
    }

    @Test
    void aListIsDrawnOnEveryPathUnlessItsCapIsOutOfReach() {
        ScreenModel local = ScreenModel.local(List.of(mod("zeta", "Zeta", rule("speed"), list("words", 64))), List.of(), RULES, DISPLAY);
        ScreenModel server = ScreenModel.awaitingServer(List.of(), RULES, DISPLAY);

        server.acceptServer(new RulesSchemaPayload(true, List.of(mod("zeta", "Zeta", rule("speed"), list("words", 64),
            list("huge", 100_000), list("none", 0)))));

        assertEquals(List.of("speed", "words"), keys(local.options("zeta")));
        assertEquals(List.of("speed", "words"), keys(server.options("zeta")));
    }

    private static OptionSchema list(String key, int maxEntries) {
        return new OptionSchema(key, "general", "General", false, OptionSchema.Kind.LIST, key, "", "[]", "[]", "", "", 16,
            List.of(), List.of(), Optional.of(ListFlavour.TEXT), Optional.empty(), maxEntries, Optional.empty());
    }

    private static OptionSchema line(String id, String parent) {
        return new OptionSchema("rules/" + id, "general", "General", false, OptionSchema.Kind.FLAGS, id, "", "inherited",
            "inherited", "", "", 0, List.of("egg"), List.of("Egg"), Optional.empty(), Optional.empty(), 0,
            Optional.of(new FlagLine(id, parent, id, "general")));
    }

    static ModSchema mod(String modId, String name, OptionSchema... options) {
        return new ModSchema(modId, name, List.of(options));
    }

    static OptionSchema rule(String key) {
        return option(key, false);
    }

    static OptionSchema display(String key) {
        return option(key, true);
    }

    static List<String> keys(List<OptionSchema> options) {
        return options.stream().map(OptionSchema::key).toList();
    }

    private static OptionSchema number(String key, String current, String min, String max) {
        return new OptionSchema(key, "general", "General", false, OptionSchema.Kind.DECIMAL, key, "", "48", current,
            min, max, 0, List.of(), List.of());
    }

    private static OptionSchema choice(String key, List<String> choices, List<String> names) {
        return new OptionSchema(key, "general", "General", false, OptionSchema.Kind.CHOICE, key, "", "a", "a", "", "",
            0, choices, names);
    }

    private static OptionSchema text(String key, int maxLength) {
        return new OptionSchema(key, "general", "General", false, OptionSchema.Kind.TEXT, key, "", "", "", "", "",
            maxLength, List.of(), List.of());
    }

    private static OptionSchema option(String key, boolean display) {
        return new OptionSchema(key, "general", "General", display, OptionSchema.Kind.INTEGER, key, "", "1", "1",
            "", "", 0, List.of(), List.of());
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
