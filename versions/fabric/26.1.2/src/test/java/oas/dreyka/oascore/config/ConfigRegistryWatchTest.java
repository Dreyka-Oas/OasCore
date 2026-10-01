package oas.dreyka.oascore.config;

import oas.dreyka.oascore.config.fixture.DemoSettings;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.watch.BrokenFile;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigRegistryWatchTest {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-09-28T10:00:00Z"), ZoneOffset.UTC);
    private static final ModTexts TEXTS = new ModTexts() {
        @Override
        public String name(String modId) {
            return "Demo";
        }

        @Override
        public Map<String, String> lang(String modId, String languageCode) {
            return Map.of();
        }
    };

    @TempDir
    Path oasRoot;

    private ConfigRegistry registry;
    private DemoSettings demo;

    @BeforeEach
    void registerDemo() {
        registry = new ConfigRegistry(oasRoot, true, CLOCK, TEXTS);
        demo = new DemoSettings(registry.define("demo"));
        registry.register("demo");
    }

    @AfterEach
    void closeRegistry() throws IOException {
        registry.close();
    }

    @Test
    void aHandEditIsAppliedWhileTheGameRuns() throws Exception {
        CountDownLatch announced = new CountDownLatch(1);
        registry.events().onRulesChanged(settings -> announced.countDown());
        Files.writeString(rulesPath(), Files.readString(rulesPath()).replace("\"sleepDistance\": 48", "\"sleepDistance\": 99"));
        assertTrue(announced.await(5, TimeUnit.SECONDS));
        assertEquals(99, demo.sleepDistance.get());
    }

    @Test
    void aHandEditNeedingRepairIsAppliedOnceThenSaved() throws Exception {
        BlockingQueue<String> announced = new LinkedBlockingQueue<>();
        AtomicInteger reloads = new AtomicInteger();
        registry.useExecutor(Side.RULES, reload -> {
            reloads.incrementAndGet();
            reload.run();
        });
        registry.events().onRulesChanged(settings -> announced.add(settings.modId()));
        Files.writeString(rulesPath(), Files.readString(rulesPath()).replace("\"sleepDistance\": 48", "\"sleepDistance\": 999"));
        assertEquals("demo", announced.poll(5, TimeUnit.SECONDS));
        assertEquals(256, demo.sleepDistance.get());
        assertTrue(Files.readString(rulesPath()).contains("\"sleepDistance\": 256"));
        assertNull(announced.poll(1, TimeUnit.SECONDS));
        assertEquals(1, reloads.get());
    }

    @Test
    void aBrokenHandEditKeepsTheValuesAndIsReported() throws Exception {
        BlockingQueue<BrokenFile> broken = new LinkedBlockingQueue<>();
        registry.events().onBrokenFile(broken::add);
        Files.writeString(rulesPath(), "{ broken");
        assertEquals(new BrokenFile("demo", rulesPath()), broken.poll(5, TimeUnit.SECONDS));
        assertEquals(48, demo.sleepDistance.get());
        assertEquals("{ broken", Files.readString(rulesPath()));
    }

    @Test
    void aBrokenHandEditIsBackedUpBeforeAnEditRewritesTheFile() throws Exception {
        BlockingQueue<BrokenFile> broken = new LinkedBlockingQueue<>();
        registry.events().onBrokenFile(broken::add);
        Files.writeString(rulesPath(), "{ broken by hand");
        assertEquals(new BrokenFile("demo", rulesPath()), broken.poll(5, TimeUnit.SECONDS));
        assertTrue(registry.edit("demo", "sleepDistance", "64", Side.RULES).isAccepted());
        Path backup = oasRoot.resolve("demo/backup/demo-20260928-100000-000.json");
        assertEquals("{ broken by hand", Files.readString(backup));
        assertTrue(Files.readString(rulesPath()).contains("\"sleepDistance\": 64"));
    }

    private Path rulesPath() {
        return oasRoot.resolve("demo").resolve("demo.json");
    }
}
