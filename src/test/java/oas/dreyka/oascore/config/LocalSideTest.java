package oas.dreyka.oascore.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.api.TestOptions;
import oas.dreyka.oascore.config.fixture.settings.MachineSettings;
import oas.dreyka.oascore.config.fixture.TestTexts;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Checks the settings kept on one computer. */
class LocalSideTest {
    @TempDir
    Path oasRoot;

    @Test
    void aDedicatedServerLoadsLocalSettingsFromTheirOwnFile() throws IOException {
        Path folder = oasRoot.resolve("machine");
        Files.createDirectories(folder);
        Files.writeString(folder.resolve("machine-local.json"), "{\"machine\": {\"cpuThreads\": 12}}");
        try (ConfigRegistry registry = new ConfigRegistry(oasRoot, false, Clock.systemUTC(), TestTexts.NONE)) {
            MachineSettings machine = new MachineSettings(registry.define("machine"));
            registry.register("machine");

            assertEquals(12, machine.cpuThreads.get());
            assertTrue(Files.readString(folder.resolve("machine.json")).contains("speed"));
            assertFalse(Files.readString(folder.resolve("machine.json")).contains("cpuThreads"));
            assertFalse(Files.exists(folder.resolve("machine-client.json")));
        }
    }

    @Test
    void theExplanationNamesTheLocalFileAndSaysItStaysOnTheComputer() throws IOException {
        try (ConfigRegistry registry = new ConfigRegistry(oasRoot, true, Clock.systemUTC(), TestTexts.NONE)) {
            new MachineSettings(registry.define("machine"));
            registry.register("machine");

            String explanation = Files.readString(oasRoot.resolve("machine/machine.md"));
            assertTrue(explanation.contains("machine-local.json"), explanation);
            assertTrue(explanation.contains("never sent"), explanation);
        }
    }

    @Test
    void localSettingsAreEditedOnlyAsLocal() throws IOException {
        try (ConfigRegistry registry = new ConfigRegistry(oasRoot, false, Clock.systemUTC(), TestTexts.NONE)) {
            MachineSettings machine = new MachineSettings(registry.define("machine"));
            registry.register("machine");

            assertFalse(registry.edit("machine", "cpuThreads", "8", Side.RULES).isAccepted());
            assertTrue(registry.edit("machine", "cpuThreads", "8", Side.LOCAL).isAccepted());
            assertEquals(8, machine.cpuThreads.get());
            assertTrue(Files.readString(oasRoot.resolve("machine/machine-local.json")).contains("\"cpuThreads\": 8"));
        }
    }

    @Test
    void anUnreadableLocalFileIsMovedToTheBackupFolder() throws IOException {
        Path folder = oasRoot.resolve("machine");
        Files.createDirectories(folder);
        Files.writeString(folder.resolve("machine-local.json"), "{ broken");
        try (ConfigRegistry registry = new ConfigRegistry(oasRoot, false, Clock.systemUTC(), TestTexts.NONE)) {
            MachineSettings machine = new MachineSettings(registry.define("machine"));
            registry.register("machine");

            assertEquals(2, machine.cpuThreads.get());
            try (var backups = Files.list(folder.resolve("backup"))) {
                assertTrue(backups.anyMatch(file -> file.getFileName().toString().startsWith("machine-local-")));
            }
        }
    }

    @Test
    void aModWithOnlyLocalSettingsHasComputerSettings() {
        ModSettings settings = new ModSettings("machine");
        TestOptions.wrap(settings).local("machine").integer("cpuThreads", 2, 1, 64);

        assertTrue(settings.hasComputerSettings());
        assertFalse(new ModSettings("empty").hasComputerSettings());
    }

    @Test
    void aCategoryOnTwoSidesNamesTheProblem() {
        ModSettings settings = new ModSettings("machine");
        TestOptions.wrap(settings).rules("general").bool("enabled", true);

        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
            () -> TestOptions.wrap(settings).local("general").integer("cpuThreads", 2, 1, 64));
        assertEquals("machine puts settings of two different sides in the category general", thrown.getMessage());
    }
}
