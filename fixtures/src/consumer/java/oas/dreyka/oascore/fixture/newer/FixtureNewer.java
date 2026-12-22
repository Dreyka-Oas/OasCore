package oas.dreyka.oascore.fixture.newer;

import net.fabricmc.api.ModInitializer;
import org.slf4j.LoggerFactory;

/** Test mod that carries OasCore and asks for a newer library than the nested test mod does. */
public final class FixtureNewer implements ModInitializer {
    @Override
    public void onInitialize() {
        LoggerFactory.getLogger("oascore_fixture_newer").info("OasCore test Newer started");
    }
}
