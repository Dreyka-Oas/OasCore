package oas.dreyka.oascore.client.sync;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import oas.dreyka.oascore.api.Side;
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
    }

    @AfterEach
    void closeRegistry() throws IOException {
        registry.close();
    }

    @Test
    void serverValuesWinUntilTheConnectionEnds() {
        AtomicInteger heard = new AtomicInteger();
        demo.sleepDistance.onChange(heard::incrementAndGet);

        RemoteRules.apply(registry, new RuleValuesPayload("demo", Map.of("sleepDistance", "100")));
        assertEquals(100, demo.sleepDistance.get());
        assertEquals(1, heard.get());

        RemoteRules.clear(registry, Runnable::run);
        assertEquals(48, demo.sleepDistance.get());
        assertEquals(2, heard.get());
    }

    @Test
    void serverValuesNeverReachTheLocalFile() throws IOException {
        RemoteRules.apply(registry, new RuleValuesPayload("demo", Map.of("sleepDistance", "100")));

        assertTrue(Files.readString(folder.resolve("demo/demo.json")).contains("\"sleepDistance\": 48"));
    }

    @Test
    void unknownKeysDisplaySettingsAndUnreadableValuesAreLeftAlone() {
        RemoteRules.apply(registry, new RuleValuesPayload("demo",
            Map.of("farAway", "3", "showParticles", "false", "wakeChance", "often")));

        assertTrue(demo.showParticles.get());
        assertEquals(0.25, demo.wakeChance.get());
    }

    @Test
    void aModThisClientDoesNotHaveIsIgnored() {
        RemoteRules.apply(registry, new RuleValuesPayload("other", Map.of("sleepDistance", "100")));

        assertEquals(48, demo.sleepDistance.get());
    }

    @Test
    void aServerValueOutsideTheLocalBoundsIsBroughtBackInside() {
        RemoteRules.apply(registry, new RuleValuesPayload("demo", Map.of("sleepDistance", "400")));

        assertEquals(256, demo.sleepDistance.get());
    }

    @Test
    void aServerTextLongerThanTheLocalLimitIsCut() {
        RemoteRules.apply(registry, new RuleValuesPayload("demo", Map.of("nameTag", "x".repeat(40))));

        assertEquals("x".repeat(16), demo.nameTag.get());
    }

    @Test
    void aLostConnectionForgetsTheServerAtOnceAndNotifiesThroughTheExecutor() throws InterruptedException {
        List<Thread> heardOn = new CopyOnWriteArrayList<>();
        List<Runnable> handedOver = new CopyOnWriteArrayList<>();
        AtomicInteger untouchedHeard = new AtomicInteger();
        demo.sleepDistance.onChange(() -> heardOn.add(Thread.currentThread()));
        demo.maxSleepers.onChange(untouchedHeard::incrementAndGet);
        RemoteRules.apply(registry, new RuleValuesPayload("demo", Map.of("sleepDistance", "100", "maxSleepers", "64")));
        heardOn.clear();

        Thread network = new Thread(() -> RemoteRules.clear(registry, handedOver::add));
        network.start();
        network.join();

        assertEquals(48, demo.sleepDistance.get());
        assertTrue(heardOn.isEmpty());
        handedOver.forEach(Runnable::run);
        assertEquals(List.of(Thread.currentThread()), heardOn);
        assertEquals(0, untouchedHeard.get());
    }

    @Test
    void aLocalEditUnderAServerValueStaysQuietUntilTheServerLeaves() {
        List<Integer> heard = new ArrayList<>();
        demo.sleepDistance.onChange(() -> heard.add(demo.sleepDistance.get()));
        RemoteRules.apply(registry, new RuleValuesPayload("demo", Map.of("sleepDistance", "100")));

        registry.edit("demo", "sleepDistance", "64", Side.RULES);
        assertEquals(100, demo.sleepDistance.get());
        assertEquals(List.of(100), heard);

        RemoteRules.clear(registry, Runnable::run);
        assertEquals(List.of(100, 64), heard);
    }
}
