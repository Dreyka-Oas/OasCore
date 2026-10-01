package oas.dreyka.oascore.client.sync;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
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
import oas.dreyka.oascore.config.fixture.DemoSettings;
import oas.dreyka.oascore.config.fixture.TestTexts;
import oas.dreyka.oascore.config.sync.payload.RuleValuesPayload;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RemoteRulesConnectionTest {
    private static final Object SERVER = new Object();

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
        rules.connect(SERVER);
    }

    @AfterEach
    void closeRegistry() throws IOException {
        registry.close();
    }

    @Test
    void serverValuesWinUntilTheConnectionEnds() {
        AtomicInteger heard = new AtomicInteger();
        demo.sleepDistance.onChange(heard::incrementAndGet);

        rules.apply(SERVER, new RuleValuesPayload("demo", Map.of("sleepDistance", "100")));
        assertEquals(100, demo.sleepDistance.get());
        assertEquals(1, heard.get());

        rules.disconnect(SERVER);
        assertEquals(48, demo.sleepDistance.get());
        assertEquals(2, heard.get());
    }

    @Test
    void aLostConnectionForgetsTheServerAtOnceAndNotifiesThroughTheExecutor() throws InterruptedException {
        List<Thread> heardOn = new CopyOnWriteArrayList<>();
        List<Runnable> handedOver = new CopyOnWriteArrayList<>();
        AtomicInteger untouchedHeard = new AtomicInteger();
        demo.sleepDistance.onChange(() -> heardOn.add(Thread.currentThread()));
        demo.maxSleepers.onChange(untouchedHeard::incrementAndGet);
        RemoteRules throughAQueue = new RemoteRules(registry, handedOver::add);
        throughAQueue.connect(SERVER);
        throughAQueue.apply(SERVER, new RuleValuesPayload("demo", Map.of("sleepDistance", "100", "maxSleepers", "64")));
        heardOn.clear();

        Thread network = new Thread(() -> throughAQueue.disconnect(SERVER));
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
        rules.apply(SERVER, new RuleValuesPayload("demo", Map.of("sleepDistance", "100")));

        registry.edit("demo", "sleepDistance", "64", Side.RULES);
        assertEquals(100, demo.sleepDistance.get());
        assertEquals(List.of(100), heard);

        rules.disconnect(SERVER);
        assertEquals(List.of(100, 64), heard);
    }

    @Test
    void aPayloadThatArrivesAfterItsConnectionEndedIsIgnored() {
        rules.disconnect(SERVER);
        rules.apply(SERVER, new RuleValuesPayload("demo", Map.of("sleepDistance", "100")));
        assertEquals(48, demo.sleepDistance.get());

        rules.connect(SERVER);
        rules.apply(SERVER, new RuleValuesPayload("demo", Map.of("sleepDistance", "100")));
        assertEquals(100, demo.sleepDistance.get());
    }
}
