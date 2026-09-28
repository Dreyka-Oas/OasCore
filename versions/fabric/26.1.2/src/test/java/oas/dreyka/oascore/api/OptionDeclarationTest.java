package oas.dreyka.oascore.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;
import oas.dreyka.oascore.config.DemoSettings;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.Setting;
import org.junit.jupiter.api.Test;

class OptionDeclarationTest {
    private final OasOptions options = TestOptions.wrap(new ModSettings("demo"));

    @Test
    void optionsKeepTheirDeclarationOrder() {
        DemoSettings demo = DemoSettings.standalone();
        assertEquals(List.of("enabled", "sleepDistance", "wakeChance", "sendMode", "maxSleepers", "nameTag", "showParticles"),
            demo.settings.settings().stream().map(Setting::key).toList());
        assertEquals(List.of("general", "limits"), demo.settings.categories(Side.RULES));
        assertEquals(List.of("display"), demo.settings.categories(Side.DISPLAY));
    }

    @Test
    void aKeyDeclaredTwiceIsRefused() {
        options.rules("general").bool("enabled", true);
        assertThrows(IllegalArgumentException.class, () -> options.rules("limits").integer("enabled", 1));
    }

    @Test
    void keysAndCategoriesAreCamelCase() {
        assertThrows(IllegalArgumentException.class, () -> options.rules("general").bool("Sleep_distance", true));
        assertThrows(IllegalArgumentException.class, () -> options.rules("General settings"));
    }

    @Test
    void aDefaultThatDoesNotFitIsRefused() {
        OptionGroup general = options.rules("general");
        assertThrows(IllegalArgumentException.class, () -> general.integer("sleepDistance", 300, 8, 256));
        assertThrows(IllegalArgumentException.class, () -> general.integer("sleepDistance", 5, 10, 1));
        assertThrows(IllegalArgumentException.class, () -> general.decimal("wakeChance", 2, 0, 1));
        assertThrows(IllegalArgumentException.class, () -> general.text("nameTag", "far too long", 4));
        assertThrows(IllegalArgumentException.class, () -> general.decimal("speed", 1.0, 0, Double.POSITIVE_INFINITY));
        assertThrows(IllegalArgumentException.class, () -> general.decimal("speed", Double.NaN, 0, 1));
    }

    @Test
    void oneCategoryCannotHoldRulesAndDisplay() {
        options.rules("general").bool("enabled", true);
        assertThrows(IllegalArgumentException.class, () -> options.display("general").bool("showParticles", true));
    }

    @Test
    void renamedFromLeadsTheFormerKeyToTheNewOne() {
        DemoSettings demo = DemoSettings.standalone();
        assertEquals(List.of("sleeperCap"), demo.maxSleepers.formerKeys());
        assertEquals(Map.of("sleeperCap", "maxSleepers"), demo.settings.formerKeys(Side.RULES));
    }

    @Test
    void aFormerKeyCannotBeACurrentKey() {
        ModSettings settings = new ModSettings("demo");
        new DemoSettings(settings).enabled.renamedFrom("nameTag");
        assertThrows(IllegalStateException.class, settings::checkFormerKeys);
    }
}
