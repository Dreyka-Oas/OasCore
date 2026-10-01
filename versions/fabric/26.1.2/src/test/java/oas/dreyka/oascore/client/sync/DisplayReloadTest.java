package oas.dreyka.oascore.client.sync;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import oas.dreyka.oascore.config.fixture.MachineSettings;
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
            ClientSync.reloadComputerSettingsOnTicks(registry);
            ClientSync.tick();
            Path display = ConfigPaths.of(folder, "demo").file(Side.DISPLAY);

            Files.writeString(display, Files.readString(display).replace("\"showParticles\": true", "\"showParticles\": false"));
            assertTrue(queuedWithin(10));

            assertTrue(demo.showParticles.get());
            ClientSync.tick();
            assertFalse(demo.showParticles.get());
        }
    }

    @Test
    void aLocalHandEditWaitsForOasCoresClientTick() throws IOException, InterruptedException {
        try (ConfigRegistry registry = new ConfigRegistry(folder, true, Clock.systemUTC(), TestTexts.NONE)) {
            MachineSettings machine = new MachineSettings(registry.define("machine"));
            registry.register("machine");
            ClientSync.reloadComputerSettingsOnTicks(registry);
            ClientSync.tick();
            Path local = ConfigPaths.of(folder, "machine").file(Side.LOCAL);

            Files.writeString(local, Files.readString(local).replace("\"cpuThreads\": 2", "\"cpuThreads\": 12"));
            assertTrue(queuedWithin(10));

            assertEquals(2, machine.cpuThreads.get());
            ClientSync.tick();
            assertEquals(12, machine.cpuThreads.get());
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
