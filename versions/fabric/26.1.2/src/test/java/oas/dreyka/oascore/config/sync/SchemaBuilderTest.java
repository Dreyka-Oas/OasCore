package oas.dreyka.oascore.config.sync;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.fixture.DemoSettings;
import oas.dreyka.oascore.config.fixture.MachineSettings;
import oas.dreyka.oascore.config.ModTexts;
import oas.dreyka.oascore.config.sync.payload.ModSchema;
import oas.dreyka.oascore.config.sync.payload.OptionSchema;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class SchemaBuilderTest {
    private static final ModTexts FRENCH = new ModTexts() {
        @Override
        public String name(String modId) {
            return "Demo";
        }

        @Override
        public Map<String, String> lang(String modId, String languageCode) {
            return "fr_fr".equals(languageCode) ? Map.of(
                "demo.config.sleepDistance", "Distance de sommeil",
                "demo.config.sleepDistance.tooltip", "À quelle distance un mob s'endort.",
                "demo.category.general", "Général",
                "demo.config.sendMode.grouped", "Groupé") : Map.of();
        }
    };

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void rulesComeInDeclarationOrderWithTheModName() {
        ModSchema schema = SchemaBuilder.build(DemoSettings.standalone().settings, Side.RULES, FRENCH, "fr_fr");

        assertEquals("demo", schema.modId());
        assertEquals("Demo", schema.name());
        assertEquals(List.of("enabled", "sleepDistance", "wakeChance", "sendMode", "maxSleepers", "nameTag"),
            schema.options().stream().map(OptionSchema::key).toList());
    }

    @Test
    void textsComeFromTheAskedLanguageAndFallBackToTheKey() {
        ModSchema schema = SchemaBuilder.build(DemoSettings.standalone().settings, Side.RULES, FRENCH, "fr_fr");
        OptionSchema distance = option(schema, "sleepDistance");
        OptionSchema enabled = option(schema, "enabled");

        assertEquals("Distance de sommeil", distance.name());
        assertEquals("À quelle distance un mob s'endort.", distance.tooltip());
        assertEquals("Général", distance.categoryTitle());
        assertEquals("enabled", enabled.name());
        assertEquals("", enabled.tooltip());
        assertEquals("limits", option(schema, "nameTag").categoryTitle());
    }

    @Test
    void eachKindCarriesWhatItsControlNeeds() {
        ModSchema schema = SchemaBuilder.build(DemoSettings.standalone().settings, Side.RULES, FRENCH, "fr_fr");
        OptionSchema distance = option(schema, "sleepDistance");
        OptionSchema chance = option(schema, "wakeChance");
        OptionSchema mode = option(schema, "sendMode");
        OptionSchema tag = option(schema, "nameTag");

        assertEquals(OptionSchema.Kind.INTEGER, distance.kind());
        assertEquals(List.of("8", "256", "48", "48"), List.of(distance.min(), distance.max(), distance.defaultText(), distance.currentText()));
        assertEquals(List.of("0", "1"), List.of(chance.min(), chance.max()));
        assertEquals(OptionSchema.Kind.CHOICE, mode.kind());
        assertEquals(List.of("grouped", "single"), mode.choices());
        assertEquals(List.of("Groupé", "single"), mode.choiceNames());
        assertEquals(OptionSchema.Kind.TEXT, tag.kind());
        assertEquals(16, tag.maxLength());
        assertFalse(tag.bounded());
        assertTrue(distance.bounded());
    }

    @Test
    void displaySettingsAreMarkedAsSuch() {
        ModSchema schema = SchemaBuilder.build(DemoSettings.standalone().settings, Side.DISPLAY, FRENCH, "en_us");

        assertEquals(List.of("showParticles"), schema.options().stream().map(OptionSchema::key).toList());
        assertTrue(schema.options().getFirst().display());
        assertEquals(OptionSchema.Kind.BOOL, schema.options().getFirst().kind());
    }

    private static OptionSchema option(ModSchema schema, String key) {
        return schema.options().stream().filter(option -> option.key().equals(key)).findFirst().orElseThrow();
    }

    @Test
    void severalSidesComeInTheOrderAsked() {
        ModSettings settings = new ModSettings("machine");
        new MachineSettings(settings);
        DemoSettings demo = new DemoSettings(new ModSettings("demo"));

        ModSchema machine = SchemaBuilder.build(settings, List.of(Side.LOCAL, Side.RULES), FRENCH, "en_us");
        ModSchema display = SchemaBuilder.build(demo.settings, List.of(Side.DISPLAY, Side.LOCAL), FRENCH, "en_us");

        assertEquals(List.of("cpuThreads", "speed"), machine.options().stream().map(OptionSchema::key).toList());
        assertEquals(List.of(true, false), machine.options().stream().map(OptionSchema::display).toList());
        assertEquals(List.of("showParticles"), display.options().stream().map(OptionSchema::key).toList());
    }
}
