package oas.dreyka.oascore.client.sync;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.fixture.settings.DemoSettings;
import oas.dreyka.oascore.config.fixture.settings.ListSettings;
import oas.dreyka.oascore.config.fixture.settings.MachineSettings;
import oas.dreyka.oascore.config.EditOutcome;
import oas.dreyka.oascore.config.fixture.GameBoot;
import oas.dreyka.oascore.config.fixture.TestTexts;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Checks which file each edit reaches. */
class EditorsTest {
    @TempDir
    Path folder;

    @BeforeAll
    static void bootstrap() {
        GameBoot.start();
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
    void theComputerEditorSendsEachSettingToItsOwnSide() throws IOException {
        try (ConfigRegistry registry = new ConfigRegistry(folder, true, Clock.systemUTC(), TestTexts.NONE)) {
            MachineSettings machine = new MachineSettings(registry.define("machine"));
            registry.register("machine");
            LocalEditor editor = new LocalEditor(registry, List.of(Side.DISPLAY, Side.LOCAL));
            List<EditOutcome> outcomes = new ArrayList<>();

            editor.submit("machine", "cpuThreads", "8", outcomes::add);
            editor.submit("machine", "speed", "9", outcomes::add);

            assertTrue(outcomes.get(0).isAccepted());
            assertEquals(Refusal.Reason.UNKNOWN_OPTION, outcomes.get(1).refusal().orElseThrow().reason());
            assertEquals(List.of(8, 3), List.of(machine.cpuThreads.get(), machine.speed.get()));
        }
    }
}
