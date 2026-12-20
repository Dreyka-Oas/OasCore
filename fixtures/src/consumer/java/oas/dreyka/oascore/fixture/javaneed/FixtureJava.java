package oas.dreyka.oascore.fixture.javaneed;

import net.fabricmc.api.ModInitializer;
import org.slf4j.LoggerFactory;

public final class FixtureJava implements ModInitializer {
    @Override
    public void onInitialize() {
        LoggerFactory.getLogger("oascore_fixture_java").info("OasCore test Java started");
    }
}
