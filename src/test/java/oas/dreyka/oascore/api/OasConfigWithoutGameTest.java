package oas.dreyka.oascore.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import oas.dreyka.oascore.api.option.IntOption;
import org.junit.jupiter.api.Test;

/** Checks what a mod can do with its settings without a launched game. */
class OasConfigWithoutGameTest {
    @Test
    void settingsAreDeclaredAndReadWithoutAGame() {
        IntOption count = OasConfig.define("nogame").rules("general").integer("count", 7, 1, 10);
        assertEquals(7, count.get());
    }

    @Test
    void registeringNeedsALaunchedGameAndLeavesDefineWorking() {
        OasOptions options = OasConfig.define("nogameregister");
        options.rules("general").bool("enabled", true);
        IllegalStateException refused = assertThrows(IllegalStateException.class, () -> OasConfig.register(options));
        assertEquals("nogameregister needs a launched game to register, declaring and reading settings do not",
            refused.getMessage());
        assertEquals("nogamelater", OasConfig.define("nogamelater").modId());
    }
}
