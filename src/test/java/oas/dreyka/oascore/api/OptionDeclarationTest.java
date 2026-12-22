package oas.dreyka.oascore.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import oas.dreyka.oascore.api.option.ChoiceOption;
import oas.dreyka.oascore.api.option.TextOption;
import oas.dreyka.oascore.api.option.list.IdKind;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.Setting;
import oas.dreyka.oascore.config.Slot;
import oas.dreyka.oascore.config.fixture.settings.DemoSettings;
import org.junit.jupiter.api.Test;

/** Checks what is refused when an option is declared. */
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
        assertThrows(IllegalArgumentException.class, () -> general.decimal("speed", 1.0, 0, Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> general.decimal("speed", Double.NaN, 0, 1));
    }

    @Test
    void oneCategoryCannotHoldRulesAndDisplay() {
        options.rules("general").bool("enabled", true);
        assertThrows(IllegalArgumentException.class, () -> options.display("general").bool("showParticles", true));
    }

    @Test
    void aNullTextOrChoiceDefaultNamesTheModTheKeyAndTheArgument() {
        OptionGroup general = options.rules("general");
        assertEquals("demo declares nameTag with a null defaultValue",
            assertThrows(NullPointerException.class, () -> general.text("nameTag", null, 16)).getMessage());
        assertEquals("demo declares sendMode with a null defaultValue",
            assertThrows(NullPointerException.class, () -> general.<DemoSettings.Mode>choice("sendMode", null)).getMessage());
    }

    @Test
    void aTextLongerThanTheServerCanReceiveIsRefused() {
        OptionGroup general = options.rules("general");
        assertThrows(IllegalArgumentException.class, () -> general.text("t", "", 8193));
        assertEquals(8192, general.text("t", "", 8192).maxLength());
    }

    @Test
    void listCapsAreCheckedAtDeclaration() {
        OptionGroup general = options.rules("general");
        assertThrows(IllegalArgumentException.class, () -> general.textList("a", List.of(), 257));
        assertThrows(IllegalArgumentException.class, () -> general.textList("b", List.of(), 16, 257));
        assertThrows(IllegalArgumentException.class, () -> general.textList("c", List.of("toolong"), 4));
        assertThrows(IllegalArgumentException.class, () -> general.integerList("d", List.of(20), 0, 10));
        assertThrows(IllegalArgumentException.class, () -> general.integerList("e", List.of(1, 1), 0, 10));
        assertThrows(IllegalArgumentException.class, () -> general.decimalList("f", List.of(), 1, 0));
        assertThrows(IllegalArgumentException.class, () -> general.idList("g", IdKind.BLOCK, List.of("Bad Id")));
        assertThrows(IllegalArgumentException.class, () -> general.idList("h", IdKind.BLOCK, List.of(), 0));
        assertEquals(64, general.textList("i", List.of(), 16).maxEntries());
        assertEquals(256, general.idList("j", IdKind.BIOME, List.of("plains"), 256).maxEntries());
        assertEquals(List.of("minecraft:plains"), general.idList("k", IdKind.BIOME, List.of("plains")).get());
    }

    @Test
    void aNullDefaultGivenToAConstructorNamesTheKeyAndTheArgument() {
        assertEquals("nameTag: default cannot be null",
            assertThrows(NullPointerException.class, () -> new TextOption("nameTag", null, 16, new Slot<>(""))).getMessage());
        assertEquals("sendMode: default cannot be null", assertThrows(NullPointerException.class,
            () -> new ChoiceOption<DemoSettings.Mode>("sendMode", null, new Slot<>(DemoSettings.Mode.GROUPED))).getMessage());
    }

    @Test
    void aBadKeyGetsTheKeyMessageWhateverTheOtherArguments() {
        OptionGroup general = options.rules("general");
        assertEquals("option key BadKey must be camelCase, like sleepDistance",
            assertThrows(IllegalArgumentException.class, () -> general.text("BadKey", null, 10)).getMessage());
        assertEquals("option key BadKey must be camelCase, like sleepDistance",
            assertThrows(IllegalArgumentException.class, () -> general.<DemoSettings.Mode>choice("BadKey", null)).getMessage());
    }
}
