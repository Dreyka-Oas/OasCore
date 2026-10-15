package oas.dreyka.oascore.client.screen.column;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.Test;

class ModIconsTest {
    @Test
    void aModWithoutIconGetsANeutralSpriteRatherThanTheOasMark() {
        Identifier fallback = ModIcons.FALLBACK;

        assertNotEquals(Identifier.fromNamespaceAndPath("oascore", "icon/oas"), fallback);
        assertNotNull(ModIconsTest.class.getResource("/assets/" + fallback.getNamespace()
            + "/textures/gui/sprites/" + fallback.getPath() + ".png"));
    }
}
