package oas.dreyka.oascore.client.sync;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.fixture.DemoSettings;
import oas.dreyka.oascore.config.EditOutcome;
import oas.dreyka.oascore.config.fixture.TestTexts;
import oas.dreyka.oascore.config.sync.payload.EditResultPayload;
import oas.dreyka.oascore.config.sync.payload.RuleValuesPayload;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConnectionWiringTest {
    private static final Object SERVER = new Object();
    private static final Object OLD_SERVER = new Object();

    @TempDir
    Path folder;

    private final List<EditOutcome> answers = new ArrayList<>();
    private final RemoteEditor editor = new RemoteEditor(edit -> {
    });
    private ConfigRegistry registry;
    private DemoSettings demo;
    private RemoteRules rules;

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @BeforeEach
    void connect() {
        registry = new ConfigRegistry(folder, true, Clock.systemUTC(), TestTexts.NONE);
        demo = new DemoSettings(registry.define("demo"));
        registry.register("demo");
        rules = new RemoteRules(registry, Runnable::run);
        ClientSync.connect(editor, rules, SERVER);
        rules.apply(SERVER, new RuleValuesPayload("demo", Map.of("sleepDistance", "100")));
        editor.submit("demo", "sleepDistance", "120", answers::add);
    }

    @AfterEach
    void closeRegistry() throws IOException {
        registry.close();
    }

    @Test
    void theEndOfAnOlderConnectionLeavesTheCurrentOneAlone() {
        ClientSync.disconnect(editor, rules, OLD_SERVER);
        editor.complete(EditResultPayload.of("demo", "sleepDistance", EditOutcome.accepted("120")));

        assertEquals(100, demo.sleepDistance.get());
        assertEquals(List.of(EditOutcome.accepted("120")), answers);
    }

    @Test
    void theEndOfTheConnectionForgetsTheServerValuesAndItsPendingEdits() {
        ClientSync.disconnect(editor, rules, SERVER);
        editor.complete(EditResultPayload.of("demo", "sleepDistance", EditOutcome.accepted("120")));

        assertEquals(48, demo.sleepDistance.get());
        assertEquals(List.of(), answers);
    }

    @Test
    void aNewConnectionStartsFromTheLocalValues() {
        ClientSync.connect(editor, rules, OLD_SERVER);
        editor.complete(EditResultPayload.of("demo", "sleepDistance", EditOutcome.accepted("120")));

        assertEquals(48, demo.sleepDistance.get());
        assertEquals(List.of(), answers);
    }
}
