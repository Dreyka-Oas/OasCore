package oas.dreyka.oascore.fixture.nested;

import net.fabricmc.api.ModInitializer;
import oas.dreyka.oascore.fixture.api.FixtureApi;
import org.slf4j.LoggerFactory;

public final class FixtureNested implements ModInitializer {
    @Override
    public void onInitialize() {
        LoggerFactory.getLogger("oascore_fixture_nested").info("OasCore test Nested started, {}", FixtureApi.greet("Nested"));
    }
}
