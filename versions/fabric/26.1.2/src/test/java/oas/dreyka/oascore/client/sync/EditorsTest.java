package oas.dreyka.oascore.client.sync;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.fixture.DemoSettings;
import oas.dreyka.oascore.config.fixture.ListSettings;
import oas.dreyka.oascore.config.fixture.MachineSettings;
import oas.dreyka.oascore.config.EditOutcome;
import oas.dreyka.oascore.config.fixture.TestTexts;
import oas.dreyka.oascore.config.sync.payload.EditResultPayload;
import oas.dreyka.oascore.config.sync.payload.EditRulePayload;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class EditorsTest {
    @TempDir
    Path folder;

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void aLocalEditGoesThroughTheRegistryAndTheFile() throws IOException {
        try (ConfigRegistry registry = new ConfigRegistry(folder, true, Clock.systemUTC(), TestTexts.NONE)) {
            DemoSettings demo = new DemoSettings(registry.define("demo"));
            registry.register("demo");
            List<EditOutcome> outcomes = new ArrayList<>();
            LocalEditor rules = new LocalEditor(registry, Side.RULES);

            rules.submit("demo", "sleepDistance", "100", outcomes::add);
            rules.submit("demo", "showParticles", "false", outcomes::add);

            assertEquals(List.of(EditOutcome.accepted("100"),
                EditOutcome.refused("", Refusal.of(Refusal.Reason.UNKNOWN_OPTION))), outcomes);
            assertEquals(100, demo.sleepDistance.get());
            assertTrue(Files.readString(folder.resolve("demo/demo.json")).contains("\"sleepDistance\": 100"));
        }
    }

    @Test
    void aLocalListEditReachesTheRuleAndTheDisplaySettingAndTheirFiles() throws IOException {
        try (ConfigRegistry registry = new ConfigRegistry(folder, true, Clock.systemUTC(), TestTexts.NONE)) {
            ListSettings lists = new ListSettings(registry.define("lists"));
            registry.register("lists");
            List<EditOutcome> outcomes = new ArrayList<>();

            new LocalEditor(registry, Side.RULES).submit("lists", "blocks", "[\"dirt\"]", outcomes::add);
            new LocalEditor(registry, Side.DISPLAY).submit("lists", "greetings", "[\"hi\",\"hello\"]", outcomes::add);

            assertEquals(List.of(EditOutcome.accepted("[\"minecraft:dirt\"]"), EditOutcome.accepted("[\"hi\",\"hello\"]")),
                outcomes);
            assertEquals(List.of("minecraft:dirt"), lists.blocks.get());
            assertEquals(List.of("hi", "hello"), lists.greetings.get());
            assertTrue(Files.readString(folder.resolve("lists/lists.json")).contains("minecraft:dirt"));
        }
    }

    @Test
    void aRemoteEditWaitsForTheServerAnswer() {
        List<EditRulePayload> sent = new ArrayList<>();
        List<EditOutcome> outcomes = new ArrayList<>();
        RemoteEditor editor = new RemoteEditor(sent::add);
        EditOutcome refused = EditOutcome.refused("48", Refusal.of(Refusal.Reason.OUT_OF_BOUNDS, "8", "256"));
        editor.connect(new Object());

        editor.submit("demo", "sleepDistance", "999", outcomes::add);
        assertEquals(List.of(new EditRulePayload("demo", "sleepDistance", "999")), sent);
        assertTrue(outcomes.isEmpty());

        editor.complete(EditResultPayload.of("demo", "sleepDistance", refused));
        editor.complete(EditResultPayload.of("demo", "sleepDistance", refused));
        assertEquals(List.of(refused), outcomes);
    }

    @Test
    void twoEditsOfTheSameSettingEachGetTheirOwnAnswer() {
        List<String> outcomes = new ArrayList<>();
        RemoteEditor editor = new RemoteEditor(payload -> {
        });
        editor.connect(new Object());

        editor.submit("demo", "sleepDistance", "100", outcome -> outcomes.add("first " + outcome.currentText()));
        editor.submit("demo", "sleepDistance", "120", outcome -> outcomes.add("second " + outcome.currentText()));
        editor.complete(EditResultPayload.of("demo", "sleepDistance", EditOutcome.accepted("100")));
        editor.complete(EditResultPayload.of("demo", "sleepDistance", EditOutcome.accepted("120")));

        assertEquals(List.of("first 100", "second 120"), outcomes);
    }

    @Test
    void aSendThatFailsLeavesNothingWaiting() {
        List<EditOutcome> outcomes = new ArrayList<>();
        RemoteEditor editor = new RemoteEditor(payload -> {
            throw new IllegalStateException("not connected");
        });
        editor.connect(new Object());

        assertThrows(IllegalStateException.class, () -> editor.submit("demo", "sleepDistance", "100", outcomes::add));
        editor.complete(EditResultPayload.of("demo", "sleepDistance", EditOutcome.accepted("100")));

        assertTrue(outcomes.isEmpty());
    }

    @Test
    void aThrowingCallbackLeavesTheNextAnswerItsOwnCallback() {
        List<String> outcomes = new ArrayList<>();
        RemoteEditor editor = new RemoteEditor(payload -> {
        });
        editor.connect(new Object());

        editor.submit("demo", "sleepDistance", "100", outcome -> {
            throw new RuntimeException("boom");
        });
        editor.submit("demo", "sleepDistance", "120", outcome -> outcomes.add(outcome.currentText()));
        editor.complete(EditResultPayload.of("demo", "sleepDistance", EditOutcome.accepted("100")));
        editor.complete(EditResultPayload.of("demo", "sleepDistance", EditOutcome.accepted("120")));

        assertEquals(List.of("120"), outcomes);
    }

    @Test
    void aMachineErrorInACallbackStillEndsTheProgram() {
        RemoteEditor editor = new RemoteEditor(payload -> {
        });
        editor.connect(new Object());

        editor.submit("demo", "sleepDistance", "100", outcome -> {
            throw new OutOfMemoryError("test");
        });

        assertThrows(OutOfMemoryError.class,
            () -> editor.complete(EditResultPayload.of("demo", "sleepDistance", EditOutcome.accepted("100"))));
    }

    @Test
    void theComputerEditorSendsEachSettingToItsOwnSide() throws IOException {
        try (ConfigRegistry registry = new ConfigRegistry(folder, true, Clock.systemUTC(), TestTexts.NONE)) {
            MachineSettings machine = new MachineSettings(registry.define("machine"));
            registry.register("machine");
            LocalEditor editor = new LocalEditor(registry, List.of(Side.DISPLAY, Side.LOCAL));
            List<EditOutcome> outcomes = new ArrayList<>();

            editor.submit("machine", "cpuThreads", "8", outcomes::add);
            editor.submit("machine", "speed", "9", outcomes::add);

            assertTrue(outcomes.getFirst().isAccepted());
            assertEquals(Refusal.Reason.UNKNOWN_OPTION, outcomes.get(1).refusal().orElseThrow().reason());
            assertEquals(List.of(8, 3), List.of(machine.cpuThreads.get(), machine.speed.get()));
        }
    }
}
