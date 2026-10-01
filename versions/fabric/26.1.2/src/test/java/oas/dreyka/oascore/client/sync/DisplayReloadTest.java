package oas.dreyka.oascore.client.sync;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.concurrent.TimeUnit;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.fixture.DemoSettings;
import oas.dreyka.oascore.config.fixture.TestTexts;
import oas.dreyka.oascore.config.io.ConfigPaths;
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
            ClientSync.reloadDisplayOnTicks(registry);
            ClientSync.tick();
            Path display = ConfigPaths.of(folder, "demo").file(Side.DISPLAY);

            Files.writeString(display, Files.readString(display).replace("\"showParticles\": true", "\"showParticles\": false"));
            assertTrue(queuedWithin(10));

            assertTrue(demo.showParticles.get());
            ClientSync.tick();
            assertFalse(demo.showParticles.get());
        }
    }

    private static boolean queuedWithin(int seconds) throws InterruptedException {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(seconds);
        while (!ClientSync.ticks().hasPending() && System.nanoTime() < deadline) {
            Thread.sleep(20);
        }
        return ClientSync.ticks().hasPending();
    }
}
