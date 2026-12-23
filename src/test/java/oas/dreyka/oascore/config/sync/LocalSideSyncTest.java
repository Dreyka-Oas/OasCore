package oas.dreyka.oascore.config.sync;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.util.Map;
import oas.dreyka.oascore.client.sync.RemoteRules;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.fixture.GameBoot;
import oas.dreyka.oascore.config.fixture.settings.MachineSettings;
import oas.dreyka.oascore.config.fixture.TestTexts;
import oas.dreyka.oascore.config.sync.payload.RuleValuesPayload;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Checks that settings kept on one computer never cross the network. */
class LocalSideSyncTest {
    private static final Object SERVER = new Object();

    @TempDir
    Path folder;

    private ConfigRegistry registry;
    private MachineSettings machine;

    @BeforeAll
    static void bootstrap() {
        GameBoot.start();
    }

    @BeforeEach
    void registerMachine() {
        registry = new ConfigRegistry(folder, true, Clock.systemUTC(), TestTexts.NONE);
        machine = new MachineSettings(registry.define("machine"));
        registry.register("machine");
    }

    @AfterEach
    void closeRegistry() throws IOException {
        registry.close();
    }

    @Test
    void theSchemaSentToAPlayerLeavesLocalSettingsOut() {
        RuleEdits.rulesSchema(RuleEdits.withRules(registry), TestTexts.NONE, "en_us").mods().forEach(mod ->
            assertFalse(mod.options().stream().anyMatch(option -> option.key().equals("cpuThreads"))));
    }

    @Test
    void theValuesSentToAPlayerLeaveLocalSettingsOut() {
        RuleBroadcast.values(registry.find("machine").orElseThrow()).forEach(payload -> {
            assertFalse(payload.values().containsKey("cpuThreads"));
            assertEquals("3", payload.values().get("speed"));
        });
    }

    @Test
    void aClientKeepsItsLocalValueWhenAServerSendsRules() {
        RemoteRules rules = new RemoteRules(registry, Runnable::run);
        rules.connect(SERVER);

        rules.apply(SERVER, new RuleValuesPayload("machine", Map.of("speed", "9", "cpuThreads", "40")));

        assertEquals(9, machine.speed.get());
        assertEquals(2, machine.cpuThreads.get());
    }
}
