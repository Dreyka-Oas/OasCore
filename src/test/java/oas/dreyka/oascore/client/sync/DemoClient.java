package oas.dreyka.oascore.client.sync;

import java.nio.file.Path;
import java.time.Clock;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.fixture.settings.DemoSettings;
import oas.dreyka.oascore.config.fixture.TestTexts;

/** A client side registry with the demo mod registered, as a player's game holds it. */
public record DemoClient(ConfigRegistry registry, DemoSettings demo) {
    public static DemoClient start(Path folder) {
        ConfigRegistry registry = new ConfigRegistry(folder, true, Clock.systemUTC(), TestTexts.NONE);
        DemoSettings demo = new DemoSettings(registry.define("demo"));
        registry.register("demo");
        return new DemoClient(registry, demo);
    }
}
