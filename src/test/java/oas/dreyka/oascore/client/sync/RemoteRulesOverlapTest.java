package oas.dreyka.oascore.client.sync;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.fixture.DemoSettings;
import oas.dreyka.oascore.config.fixture.TestTexts;
import oas.dreyka.oascore.config.sync.payload.RuleValuesPayload;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RemoteRulesOverlapTest {
    private static final Object FIRST_SERVER = new Object();
    private static final Object SECOND_SERVER = new Object();

    @TempDir
    Path folder;

    private ConfigRegistry registry;
    private DemoSettings demo;
    private final List<Runnable> nextTick = new ArrayList<>();
    private RemoteRules rules;

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @BeforeEach
    void registerDemo() {
        registry = new ConfigRegistry(folder, true, Clock.systemUTC(), TestTexts.NONE);
        demo = new DemoSettings(registry.define("demo"));
        registry.register("demo");
        rules = new RemoteRules(registry, nextTick::add);
    }

    @AfterEach
    void closeRegistry() throws IOException {
        registry.close();
    }

    @Test
    void theLastServerLeavingLateLeavesTheNewOneAlone() {
        rules.connect(FIRST_SERVER);
        rules.apply(FIRST_SERVER, distance("100"));
        rules.connect(SECOND_SERVER);
        rules.apply(SECOND_SERVER, distance("200"));

        rules.disconnect(FIRST_SERVER);
        assertEquals(200, demo.sleepDistance.get());

        rules.apply(SECOND_SERVER, distance("150"));
        rules.apply(FIRST_SERVER, distance("99"));
        assertEquals(150, demo.sleepDistance.get());
    }

    @Test
    void aConnectionLostWhileItsValuesAreAnnouncedIsHeardOnce() {
        List<Integer> heard = new ArrayList<>();
        rules.connect(FIRST_SERVER);
        demo.sleepDistance.onChange(() -> rules.disconnect(FIRST_SERVER));
        demo.maxSleepers.onChange(() -> heard.add(demo.maxSleepers.get()));
        Map<String, String> values = new LinkedHashMap<>();
        values.put("sleepDistance", "100");
        values.put("maxSleepers", "100");

        rules.apply(FIRST_SERVER, new RuleValuesPayload("demo", values));
        nextTick.forEach(Runnable::run);

        assertEquals(List.of(64), heard);
    }

    private static RuleValuesPayload distance(String value) {
        return new RuleValuesPayload("demo", Map.of("sleepDistance", value));
    }
}
