package oas.dreyka.oascore.config.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.fixture.settings.DemoSettings;
import oas.dreyka.oascore.config.EditOutcome;
import oas.dreyka.oascore.config.fixture.FileSystemSupport;
import oas.dreyka.oascore.config.fixture.TestClock;
import oas.dreyka.oascore.config.fixture.TestTexts;
import oas.dreyka.oascore.config.io.LoadReport;
import oas.dreyka.oascore.config.watch.BrokenFile;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Checks what operators are told after each hand edit. */
class ConfigReloadTest {
    private static final Clock CLOCK = TestClock.FIXED;
    private static final String WRONG_TYPE = "{\"general\": {\"sleepDistance\": \"far\"}}";

    @TempDir
    Path oasRoot;

    private final BlockingQueue<Runnable> reloads = new LinkedBlockingQueue<>();
    private ConfigRegistry registry;

    @BeforeEach
    void defineDemo() throws IOException {
        registry = new ConfigRegistry(oasRoot, true, CLOCK, TestTexts.NONE);
        new DemoSettings(registry.define("demo"));
        registry.useExecutor(Side.RULES, reloads::add);
        Files.createDirectories(rulesFile().getParent());
    }

    @AfterEach
    void closeRegistry() throws IOException {
        registry.close();
    }

    @Test
    void aCleanHandEditClearsWhatOperatorsHearAtJoin() throws Exception {
        Files.writeString(rulesFile(), WRONG_TYPE);
        registry.register("demo");
        assertTrue(registry.lastRulesReport("demo").filter(LoadReport::hasProblems).isPresent());
        handEdit("{\"general\": {\"sleepDistance\": 70}}");
        assertTrue(registry.lastRulesReport("demo").filter(LoadReport::hasProblems).isEmpty());
    }

    @Test
    void aProblemBroughtByAHandEditIsToldOnce() throws Exception {
        List<LoadReport> told = new CopyOnWriteArrayList<>();
        registry.events().onProblemsFound((modId, report) -> told.add(report));
        registry.register("demo");
        handEdit(WRONG_TYPE);
        assertEquals(1, told.size());
        assertEquals(LoadReport.Kind.WRONG_TYPE, told.get(0).problems().get(0).kind());
        assertEquals(told.get(0), registry.lastRulesReport("demo").orElseThrow());
    }

    @Test
    void theSameBrokenContentIsToldOnceAndANewOneAgain() throws Exception {
        List<BrokenFile> broken = new CopyOnWriteArrayList<>();
        registry.events().onBrokenFile(broken::add);
        registry.register("demo");
        handEdit("{ broken");
        handEdit("{ broken");
        assertEquals(1, broken.size());
        handEdit("{ broken again");
        assertEquals(2, broken.size());
    }

    @Test
    void aBrokenFileRepairedByHandIsNotBackedUpAtTheNextEdit() throws Exception {
        registry.register("demo");
        handEdit("{ broken");
        handEdit("{\"general\": {\"sleepDistance\": 70}}");
        assertEquals(EditOutcome.accepted("64"), registry.edit("demo", "sleepDistance", "64", Side.RULES));
        assertTrue(Files.notExists(oasRoot.resolve("demo/backup")));
    }

    @Test
    void aBrokenFileThatCannotBeBackedUpIsKeptAndTheEditIsNotSaved() throws Exception {
        registry.register("demo");
        FileSystemSupport.blockBackups(oasRoot);
        handEdit("{ broken by hand");
        assertEquals(EditOutcome.refused("64", Refusal.of(Refusal.Reason.NOT_SAVED)),
            registry.edit("demo", "sleepDistance", "64", Side.RULES));
        assertEquals("{ broken by hand", Files.readString(rulesFile()));
    }

    @Test
    void aFolderPutInPlaceOfTheFileIsNeverMoved() throws Exception {
        registry.register("demo");
        Files.delete(rulesFile());
        Files.createDirectory(rulesFile());
        runReloads();
        registry.edit("demo", "sleepDistance", "64", Side.RULES);
        assertTrue(Files.isDirectory(rulesFile()));
        assertTrue(Files.notExists(oasRoot.resolve("demo/backup")));
    }

    private void handEdit(String content) throws Exception {
        Files.writeString(rulesFile(), content);
        runReloads();
    }

    private void runReloads() throws InterruptedException {
        Runnable reload = reloads.poll(5, TimeUnit.SECONDS);
        assertNotNull(reload);
        for (; reload != null; reload = reloads.poll()) {
            reload.run();
        }
    }

    private Path rulesFile() {
        return oasRoot.resolve("demo/demo.json");
    }
}
