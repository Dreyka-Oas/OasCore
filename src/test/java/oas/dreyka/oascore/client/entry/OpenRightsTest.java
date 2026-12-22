package oas.dreyka.oascore.client.entry;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import oas.dreyka.oascore.api.TestOptions;
import oas.dreyka.oascore.config.ModSettings;
import org.junit.jupiter.api.Test;

/** Checks who may open the settings screen, and what the others are told. */
class OpenRightsTest {
    @Test
    void outsideAWorldTheScreenAlwaysOpens() {
        assertEquals(Optional.empty(), OpenRights.refusal(false, false, false, false));
    }

    @Test
    void displaySettingsOpenItForEveryPlayer() {
        assertEquals(Optional.empty(), OpenRights.refusal(true, true, false, false));
    }

    @Test
    void rulesOpenItForWhoeverMayEditThem() {
        assertEquals(Optional.empty(), OpenRights.refusal(true, false, true, true));
    }

    @Test
    void aPlayerWhoMayNotEditTheRulesIsSentToTheOperators() {
        assertEquals(Optional.of("oascore.command.reserved"), OpenRights.refusal(true, false, true, false));
    }

    @Test
    void anOperatorOnAServerWithoutOasCoreIsToldWhy() {
        assertEquals(Optional.of("oascore.command.no_oascore"), OpenRights.refusal(true, false, false, true));
        assertEquals(Optional.of("oascore.command.no_oascore"), OpenRights.refusal(true, false, false, false));
    }

    @Test
    void aModWithOnlyLocalSettingsOpensItForEveryPlayer() {
        ModSettings settings = new ModSettings("machine");
        TestOptions.wrap(settings).local("machine").integer("cpuThreads", 2, 1, 64);

        assertEquals(Optional.empty(), OpenRights.refusal(true, settings.hasComputerSettings(), true, false));
    }
}
