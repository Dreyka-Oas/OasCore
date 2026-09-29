package oas.dreyka.oascore.client.screen.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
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

        model.updateCurrent("zeta", "speed", "7");

        assertEquals("7", model.options("zeta").getFirst().currentText());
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

    private static OptionSchema option(String key, boolean display) {
        return new OptionSchema(key, "general", "General", display, OptionSchema.Kind.INTEGER, key, "", "1", "1",
            "", "", 0, List.of(), List.of());
    }
}
