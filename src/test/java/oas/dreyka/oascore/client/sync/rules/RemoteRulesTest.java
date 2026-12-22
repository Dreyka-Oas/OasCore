package oas.dreyka.oascore.client.sync.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import oas.dreyka.oascore.client.sync.DemoClient;
import oas.dreyka.oascore.client.sync.RemoteRules;
import oas.dreyka.oascore.config.ConfigRegistry;
import java.util.List;
import oas.dreyka.oascore.config.fixture.settings.DemoSettings;
import oas.dreyka.oascore.config.fixture.GameBoot;
import oas.dreyka.oascore.config.fixture.settings.ListSettings;
import oas.dreyka.oascore.config.sync.payload.RuleValuesPayload;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Checks which values of a server are taken, and that they never reach the local file. */
class RemoteRulesTest {
    private static final Object SERVER = new Object();

    @TempDir
    Path folder;

    private ConfigRegistry registry;
    private DemoSettings demo;
    private ListSettings lists;
    private RemoteRules rules;

    @BeforeAll
    static void bootstrap() {
        GameBoot.start();
    }

    @BeforeEach
    void registerDemo() {
        DemoClient client = DemoClient.start(folder);
        registry = client.registry();
        demo = client.demo();
        lists = new ListSettings(registry.define("lists"));
        registry.register("lists");
        rules = new RemoteRules(registry, Runnable::run);
        rules.connect(SERVER);
    }

    @AfterEach
    void closeRegistry() throws IOException {
        registry.close();
    }

    @Test
    void serverValuesNeverReachTheLocalFile() throws IOException {
        rules.apply(SERVER, new RuleValuesPayload("demo", Map.of("sleepDistance", "100")));

        assertTrue(Files.readString(folder.resolve("demo/demo.json")).contains("\"sleepDistance\": 48"));
    }

    @Test
    void aServerListReachesTheClientAndAnUnreadableOneIsLeftAlone() {
        rules.apply(SERVER, new RuleValuesPayload("lists", Map.of("blocks", "[\"dirt\",\"mymod:ore\"]", "heights", "not a list")));

        assertEquals(List.of("minecraft:dirt", "mymod:ore"), lists.blocks.get());
        assertEquals(List.of(64), lists.heights.get());
    }

    @Test
    void aServerListPastTheLocalCapKeepsItsFirstEntries() {
        rules.apply(SERVER, new RuleValuesPayload("lists", Map.of("blocks", "[\"a\",\"b\",\"c\",\"d\",\"e\",\"f\",\"g\",\"h\",\"i\"]")));

        assertEquals(8, lists.blocks.get().size());
        assertEquals("minecraft:a", lists.blocks.get().get(0));
    }

    @Test
    void unknownKeysDisplaySettingsAndUnreadableValuesAreLeftAlone() {
        rules.apply(SERVER, new RuleValuesPayload("demo",
            Map.of("farAway", "3", "showParticles", "false", "wakeChance", "often")));

        assertTrue(demo.showParticles.get());
        assertEquals(0.25, demo.wakeChance.get());
    }

    @Test
    void aModThisClientDoesNotHaveIsIgnored() {
        rules.apply(SERVER, new RuleValuesPayload("other", Map.of("sleepDistance", "100")));

        assertEquals(48, demo.sleepDistance.get());
    }

    @Test
    void aServerValueOutsideTheLocalBoundsIsBroughtBackInside() {
        rules.apply(SERVER, new RuleValuesPayload("demo", Map.of("sleepDistance", "400")));

        assertEquals(256, demo.sleepDistance.get());
    }

    @Test
    void aServerNumberAnIntCannotHoldIsBroughtToTheLocalBound() {
        rules.apply(SERVER, new RuleValuesPayload("demo", Map.of("sleepDistance", "99999999999", "maxSleepers", "-99999999999")));

        assertEquals(256, demo.sleepDistance.get());
        assertEquals(1, demo.maxSleepers.get());
    }

    @Test
    void aServerTextLongerThanTheLocalLimitIsCut() {
        rules.apply(SERVER, new RuleValuesPayload("demo", Map.of("nameTag", "x".repeat(40))));

        assertEquals("x".repeat(16), demo.nameTag.get());
    }
}
