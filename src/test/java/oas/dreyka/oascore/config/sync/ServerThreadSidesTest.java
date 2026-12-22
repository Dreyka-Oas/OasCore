package oas.dreyka.oascore.config.sync;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.fixture.settings.MachineSettings;
import oas.dreyka.oascore.config.fixture.TestTexts;
import oas.dreyka.oascore.config.fixture.Waits;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Checks which thread applies a hand edit on each kind of server. */
class ServerThreadSidesTest {
    @TempDir
    Path oasRoot;

    private final BlockingQueue<Runnable> serverThread = new LinkedBlockingQueue<>();
    private final Executor server = serverThread::add;
    private ConfigRegistry registry;
    private MachineSettings machine;

    @AfterEach
    void closeRegistry() throws IOException {
        registry.close();
    }

    @Test
    void aDedicatedServerAppliesLocalHandEditsOnItsOwnThread() throws Exception {
        register(false);
        ServerSync.useServerThread(registry, server, true);

        editThreads(12);
        Runnable reload = serverThread.poll(5, TimeUnit.SECONDS);

        assertNotNull(reload);
        assertEquals(2, machine.cpuThreads.get());
        reload.run();
        assertEquals(12, machine.cpuThreads.get());
    }

    @Test
    void aStoppedDedicatedServerNoLongerHoldsLocalHandEdits() throws Exception {
        register(false);
        ServerSync.useServerThread(registry, server, true);
        ServerSync.dropServerThread(registry, true);

        editThreads(12);

        awaitThreads(12);
        assertNull(serverThread.poll());
    }

    @Test
    void anIntegratedServerLeavesLocalHandEditsToTheClient() throws Exception {
        register(true);
        BlockingQueue<Runnable> clientTicks = new LinkedBlockingQueue<>();
        registry.useExecutor(Side.LOCAL, clientTicks::add);
        ServerSync.useServerThread(registry, server, false);

        editThreads(12);

        assertNotNull(clientTicks.poll(5, TimeUnit.SECONDS));
        assertNull(serverThread.poll());
    }

    private void register(boolean client) {
        registry = new ConfigRegistry(oasRoot, client, Clock.systemUTC(), TestTexts.NONE);
        machine = new MachineSettings(registry.define("machine"));
        registry.register("machine");
    }

    private void editThreads(int threads) throws IOException {
        Path file = oasRoot.resolve("machine/machine-local.json");
        Files.writeString(file, Files.readString(file).replace("\"cpuThreads\": 2", "\"cpuThreads\": " + threads));
    }

    private void awaitThreads(int threads) throws InterruptedException {
        Waits.until(() -> machine.cpuThreads.get() == threads, 5);
        assertEquals(threads, machine.cpuThreads.get());
    }
}
