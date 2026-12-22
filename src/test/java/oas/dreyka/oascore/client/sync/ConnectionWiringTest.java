package oas.dreyka.oascore.client.sync;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import oas.dreyka.oascore.client.screen.model.ScreenModel;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.fixture.settings.DemoSettings;
import oas.dreyka.oascore.config.EditOutcome;
import oas.dreyka.oascore.config.fixture.GameBoot;
import oas.dreyka.oascore.config.storage.LogLines;
import oas.dreyka.oascore.config.sync.payload.EditResultPayload;
import oas.dreyka.oascore.config.sync.payload.schema.ModSchema;
import oas.dreyka.oascore.config.sync.payload.schema.OptionSchema;
import oas.dreyka.oascore.config.sync.payload.RuleValuesPayload;
import oas.dreyka.oascore.config.sync.payload.RulesSchemaPayload;
import oas.dreyka.oascore.config.sync.payload.schema.TestSchemas;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Checks what the start and the end of a connection change on the client. */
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
        GameBoot.start();
    }

    @BeforeEach
    void connect() {
        DemoClient client = DemoClient.start(folder);
        registry = client.registry();
        demo = client.demo();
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
    void theEndOfTheConnectionForgetsTheServerValuesAndSettlesItsPendingEdits() {
        ClientSync.disconnect(editor, rules, SERVER);
        editor.complete(EditResultPayload.of("demo", "sleepDistance", EditOutcome.accepted("120")));

        assertEquals(48, demo.sleepDistance.get());
        assertSettledAsNotSent();
    }

    @Test
    void aNewConnectionStartsFromTheLocalValues() {
        ClientSync.connect(editor, rules, OLD_SERVER);
        editor.complete(EditResultPayload.of("demo", "sleepDistance", EditOutcome.accepted("120")));

        assertEquals(48, demo.sleepDistance.get());
        assertSettledAsNotSent();
    }

    @Test
    void aRuleTheScreenCannotDrawIsReportedAgainOnTheNextConnection() {
        OptionSchema rule = TestSchemas.emptyChoice("wiredSound", false);
        RulesSchemaPayload schema = new RulesSchemaPayload(true, List.of(new ModSchema("demo", "Demo", List.of(rule))));

        try (LogLines log = new LogLines()) {
            ScreenModel.awaitingServer(List.of(), editor, editor).acceptServer(schema);
            ClientSync.connect(editor, rules, OLD_SERVER);
            ScreenModel.awaitingServer(List.of(), editor, editor).acceptServer(schema);

            assertEquals(2, log.startingWith("demo option wiredSound ").size());
        }
    }

    private void assertSettledAsNotSent() {
        assertEquals(1, answers.size());
        assertFalse(answers.get(0).isAccepted());
    }
}
