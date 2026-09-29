package oas.dreyka.oascore.fixture.newer;

import net.fabricmc.api.ModInitializer;
import org.slf4j.LoggerFactory;

public final class FixtureNewer implements ModInitializer {
    @Override
    public void onInitialize() {
        LoggerFactory.getLogger("oascore_fixture_newer").info("OasCore test Newer started");
    }
}
