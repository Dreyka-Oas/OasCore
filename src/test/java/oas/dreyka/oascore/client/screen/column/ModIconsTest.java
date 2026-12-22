package oas.dreyka.oascore.client.screen.column;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

/** Checks the icon shown for a mod without one. */
class ModIconsTest {
    @Test
    void aModWithoutIconGetsANeutralSpriteRatherThanTheOasMark() {
        String fallback = ModIcons.FALLBACK;

        assertNotEquals("oascore:icon/oas", fallback);
        assertNotNull(ModIconsTest.class.getResource("/assets/" + fallback.replace(":", "/textures/gui/sprites/") + ".png"));
    }
}
