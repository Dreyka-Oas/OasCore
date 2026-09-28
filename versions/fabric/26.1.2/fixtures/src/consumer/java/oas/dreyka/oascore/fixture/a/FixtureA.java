package oas.dreyka.oascore.fixture.a;

import net.fabricmc.api.ModInitializer;
import oas.dreyka.oascore.fixture.api.FixtureApi;
import org.slf4j.LoggerFactory;

public final class FixtureA implements ModInitializer {
    @Override
    public void onInitialize() {
        LoggerFactory.getLogger("oascore_fixture_a").info("OasCore test A started, {}", FixtureApi.greet("A"));
    }
}
