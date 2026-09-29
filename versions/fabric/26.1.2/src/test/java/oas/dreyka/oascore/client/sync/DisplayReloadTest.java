package oas.dreyka.oascore.client.sync;

import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.concurrent.TimeUnit;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.DemoSettings;
import oas.dreyka.oascore.config.TestTexts;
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
    void aDisplayHandEditReachesMemoryAtAClientTickWithoutMinecraftsQueue() throws IOException, InterruptedException {
        try (ConfigRegistry registry = new ConfigRegistry(folder, true, Clock.systemUTC(), TestTexts.NONE)) {
            DemoSettings demo = new DemoSettings(registry.define("demo"));
            registry.register("demo");
            ClientSync.reloadDisplayOnTicks(registry);
            Path display = ConfigPaths.of(folder, "demo").file(Side.DISPLAY);

            Files.writeString(display, Files.readString(display).replace("\"showParticles\": true", "\"showParticles\": false"));
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
            while (demo.showParticles.get() && System.nanoTime() < deadline) {
                Thread.sleep(50);
                ClientSync.tick();
            }

            assertFalse(demo.showParticles.get());
        }
    }
}
