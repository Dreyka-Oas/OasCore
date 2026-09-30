package oas.dreyka.oascore.client.sync;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.DemoSettings;
import oas.dreyka.oascore.config.TestTexts;
import oas.dreyka.oascore.config.io.ConfigPaths;
import oas.dreyka.oascore.config.sync.payload.Payloads;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DisplayReloadTest {
    @TempDir
    Path folder;

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void aDisplayHandEditWaitsForOasCoresClientTick() throws IOException, InterruptedException {
        try (ConfigRegistry registry = new ConfigRegistry(folder, true, Clock.systemUTC(), TestTexts.NONE)) {
            DemoSettings demo = new DemoSettings(registry.define("demo"));
            registry.register("demo");
            Payloads.register();
            ClientSync.register(registry);
            CountDownLatch rulesReloaded = new CountDownLatch(1);
            registry.events().onRulesChanged(settings -> rulesReloaded.countDown());
            ConfigPaths paths = ConfigPaths.of(folder, "demo");

            replace(paths.file(Side.DISPLAY), "\"showParticles\": true", "\"showParticles\": false");
            replace(paths.file(Side.RULES), "\"sleepDistance\": 48", "\"sleepDistance\": 100");
            assertTrue(rulesReloaded.await(10, TimeUnit.SECONDS));

            assertTrue(demo.showParticles.get());
            ClientSync.tick();
            assertFalse(demo.showParticles.get());
        }
    }

    private static void replace(Path file, String from, String to) throws IOException {
        Files.writeString(file, Files.readString(file).replace(from, to));
    }
}
