package oas.dreyka.oascore.client.sync;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.Map;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.DemoSettings;
import oas.dreyka.oascore.config.TestTexts;
import oas.dreyka.oascore.config.sync.payload.RuleValuesPayload;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RemoteRulesTest {
    @TempDir
    Path folder;

    private ConfigRegistry registry;
    private DemoSettings demo;
    private RemoteRules rules;

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @BeforeEach
    void registerDemo() {
        registry = new ConfigRegistry(folder, true, Clock.systemUTC(), TestTexts.NONE);
        demo = new DemoSettings(registry.define("demo"));
        registry.register("demo");
        rules = new RemoteRules(registry, Runnable::run);
        rules.connect();
    }

    @AfterEach
    void closeRegistry() throws IOException {
        registry.close();
    }

    @Test
    void serverValuesNeverReachTheLocalFile() throws IOException {
        rules.apply(new RuleValuesPayload("demo", Map.of("sleepDistance", "100")));

        assertTrue(Files.readString(folder.resolve("demo/demo.json")).contains("\"sleepDistance\": 48"));
    }

    @Test
    void unknownKeysDisplaySettingsAndUnreadableValuesAreLeftAlone() {
        rules.apply(new RuleValuesPayload("demo",
            Map.of("farAway", "3", "showParticles", "false", "wakeChance", "often")));

        assertTrue(demo.showParticles.get());
        assertEquals(0.25, demo.wakeChance.get());
    }

    @Test
    void aModThisClientDoesNotHaveIsIgnored() {
        rules.apply(new RuleValuesPayload("other", Map.of("sleepDistance", "100")));

        assertEquals(48, demo.sleepDistance.get());
    }

    @Test
    void aServerValueOutsideTheLocalBoundsIsBroughtBackInside() {
        rules.apply(new RuleValuesPayload("demo", Map.of("sleepDistance", "400")));

        assertEquals(256, demo.sleepDistance.get());
    }

    @Test
    void aServerTextLongerThanTheLocalLimitIsCut() {
        rules.apply(new RuleValuesPayload("demo", Map.of("nameTag", "x".repeat(40))));

        assertEquals("x".repeat(16), demo.nameTag.get());
    }
}
