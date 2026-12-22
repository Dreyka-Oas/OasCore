package oas.dreyka.oascore.client.boot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Queue;
import oas.dreyka.oascore.boot.TestLogs;
import oas.dreyka.oascore.boot.report.InstallProblem.Minimum;
import oas.dreyka.oascore.boot.report.InstallReport;
import oas.dreyka.oascore.boot.report.TestProblems;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.event.Level;
import org.slf4j.event.SubstituteLoggingEvent;

/** Checks when a quick play is stopped, and what the log says then. */
class InstallProblemGateTest {
    private final Queue<SubstituteLoggingEvent> events = new ArrayDeque<>();
    private final Logger logger = TestLogs.recording(events);

    @Test
    void aCancelledQuickPlayLogsTheProblemAtError() throws Exception {
        InstallReport report = new InstallReport(List.of(TestProblems.missingFabricApi(List.of("OasCore"))));

        assertTrue(InstallProblemGate.cancelsQuickPlay(report, logger));

        assertEquals(List.of(
            "Fabric API: not installed. Minimum version: 0.155.3. Needed by: OasCore. Download: https://modrinth.com/mod/fabric-api"),
            events.stream().filter(event -> event.getLevel() == Level.ERROR).map(SubstituteLoggingEvent::getMessage).toList());
    }

    @Test
    void aSoundInstallLetsQuickPlayGoWithoutALine() {
        assertFalse(InstallProblemGate.cancelsQuickPlay(new InstallReport(List.of()), logger));

        assertEquals(List.of(), List.copyOf(events));
    }
}
