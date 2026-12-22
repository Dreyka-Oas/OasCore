package oas.dreyka.oascore.fixture.b;

import net.fabricmc.api.ModInitializer;
import oas.dreyka.oascore.fixture.api.FixtureApi;
import org.slf4j.LoggerFactory;

/** Second test mod that logs its start with an answer of the fixture API. */
public final class FixtureB implements ModInitializer {
    @Override
    public void onInitialize() {
        LoggerFactory.getLogger("oascore_fixture_b").info("OasCore test B started, {}", FixtureApi.greet("B"));
    }
}
