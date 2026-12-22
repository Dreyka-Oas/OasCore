package oas.dreyka.oascore.config.registry;

import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.EditOutcome;
import oas.dreyka.oascore.config.fixture.TestTexts;
import oas.dreyka.oascore.config.fixture.settings.DemoSettings;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.config.fixture.TestClock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Checks edits that repeat a value or cannot be written. */
class ConfigRegistryEditTest {
    private static final Clock CLOCK = TestClock.FIXED;

    @TempDir
    Path oasRoot;

    private final BlockingQueue<Runnable> reloads = new LinkedBlockingQueue<>();
    private ConfigRegistry registry;
    private DemoSettings demo;

    @BeforeEach
    void registerDemo() {
        registry = new ConfigRegistry(oasRoot, true, CLOCK, TestTexts.NONE);
        demo = new DemoSettings(registry.define("demo"));
        registry.register("demo");
        registry.useExecutor(Side.RULES, reloads::add);
    }

    @AfterEach
    void closeRegistry() throws IOException {
        registry.close();
    }

    @Test
    void anEditThatCannotBeWrittenStaysInUseAndIsSavedWhenTriedAgain() throws IOException {
        List<Integer> announced = new ArrayList<>();
        registry.events().onRulesChanged(settings -> announced.add(demo.sleepDistance.get()));
        AtomicInteger heard = new AtomicInteger();
        demo.sleepDistance.onChange(heard::incrementAndGet);
        Path folder = oasRoot.resolve("demo");
        Path away = oasRoot.resolve("away");
        Files.move(folder, away);
        Files.writeString(folder, "a file where the folder should be, no user can write inside");
        try {
            EditOutcome outcome = registry.edit("demo", "sleepDistance", "64", Side.RULES);
            assertEquals(EditOutcome.refused("64", Refusal.of(Refusal.Reason.NOT_SAVED)), outcome);
        } finally {
            Files.delete(folder);
            Files.move(away, folder);
        }
        assertEquals(List.of(64, 1, 64), List.of(demo.sleepDistance.get(), heard.get(), announced.get(0)));
        assertEquals(1, announced.size());
        assertEquals(EditOutcome.accepted("64"), registry.edit("demo", "sleepDistance", "64", Side.RULES));
        assertTrue(Files.readString(rulesFile()).contains("\"sleepDistance\": 64"));
    }

    @Test
    void anEditRepeatingTheValueInUseStillBacksUpAndRewritesABrokenFile() throws Exception {
        Files.writeString(rulesFile(), "{ broken by hand");
        Runnable reload = reloads.poll(5, TimeUnit.SECONDS);
        assertNotNull(reload);
        reload.run();
        assertEquals(EditOutcome.accepted("48"), registry.edit("demo", "sleepDistance", "48", Side.RULES));
        assertEquals("{ broken by hand", Files.readString(oasRoot.resolve("demo/backup/" + TestClock.FIRST_BACKUP)));
        assertTrue(Files.readString(rulesFile()).contains("\"sleepDistance\": 48"));
    }

    @Test
    void anEditOfOneOptionLeavesAPickedChoiceAlone() throws IOException {
        assertEquals(EditOutcome.accepted("single"), registry.edit("demo", "sendMode", "single", Side.RULES));
        AtomicInteger heard = new AtomicInteger();
        demo.sendMode.onChange(heard::incrementAndGet);
        assertEquals(EditOutcome.accepted("64"), registry.edit("demo", "sleepDistance", "64", Side.RULES));
        assertEquals(List.of(DemoSettings.Mode.SINGLE, 0), List.of(demo.sendMode.get(), heard.get()));
        assertTrue(Files.readString(rulesFile()).contains("\"sendMode\": \"single\""));
    }

    @Test
    void anEditThatChangesNothingIsNeitherSavedNorAnnounced() throws IOException {
        List<String> announced = new ArrayList<>();
        registry.events().onRulesChanged(settings -> announced.add(settings.modId()));
        assertEquals(EditOutcome.accepted("64"), registry.edit("demo", "sleepDistance", "64", Side.RULES));
        Files.delete(rulesFile());
        assertEquals(EditOutcome.accepted("64"), registry.edit("demo", "sleepDistance", "64", Side.RULES));
        assertFalse(Files.exists(rulesFile()));
        assertEquals(List.of("demo"), announced);
    }

    private Path rulesFile() {
        return oasRoot.resolve("demo/demo.json");
    }
}
