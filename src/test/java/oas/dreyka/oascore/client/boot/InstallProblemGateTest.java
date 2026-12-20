package oas.dreyka.oascore.client.boot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Optional;
import java.util.Queue;
import net.fabricmc.loader.api.Version;
import oas.dreyka.oascore.boot.report.InstallProblem;
import oas.dreyka.oascore.boot.report.InstallProblem.Kind;
import oas.dreyka.oascore.boot.report.InstallProblem.Minimum;
import oas.dreyka.oascore.boot.report.InstallReport;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.event.EventRecordingLogger;
import org.slf4j.event.Level;
import org.slf4j.event.SubstituteLoggingEvent;
import org.slf4j.helpers.SubstituteLogger;

class InstallProblemGateTest {
    private final Queue<SubstituteLoggingEvent> events = new ArrayDeque<>();
    private final Logger logger = new EventRecordingLogger(new SubstituteLogger("OasCore", events, false), events);

    @Test
    void aCancelledQuickPlayLogsTheProblemAtError() throws Exception {
        InstallReport report = new InstallReport(List.of(new InstallProblem("fabric-api", "Fabric API", Kind.MISSING,
            Optional.empty(), Optional.of(new Minimum(Version.parse("0.155.3"), false)), List.of("OasCore"), List.of(),
            "https://modrinth.com/mod/fabric-api")));

        assertTrue(InstallProblemGate.cancelsQuickPlay(report, logger));

        assertEquals(List.of(
            "Fabric API: not installed. Minimum version: 0.155.3. Needed by: OasCore. Download: https://modrinth.com/mod/fabric-api"),
            events.stream().filter(event -> event.getLevel() == Level.ERROR).map(SubstituteLoggingEvent::getMessage).toList());
    }

    @Test
    void aSoundInstallLetsQuickPlayGoWithoutALine() {
        assertFalse(InstallProblemGate.cancelsQuickPlay(InstallReport.CLEAN, logger));

        assertEquals(List.of(), List.copyOf(events));
    }
}
