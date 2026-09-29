package oas.dreyka.oascore.client.entry;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class OpenRightsTest {
    @Test
    void outsideAWorldTheScreenAlwaysOpens() {
        assertTrue(OpenRights.canOpen(false, false, false, false));
    }

    @Test
    void displaySettingsOpenItForEveryPlayer() {
        assertTrue(OpenRights.canOpen(true, true, false, false));
    }

    @Test
    void rulesOpenItForWhoeverMayEditThem() {
        assertTrue(OpenRights.canOpen(true, false, true, true));
    }

    @Test
    void aPlayerWithNothingToChangeIsTurnedAway() {
        assertFalse(OpenRights.canOpen(true, false, true, false));
        assertFalse(OpenRights.canOpen(true, false, false, true));
    }
}
