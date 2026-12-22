package oas.dreyka.oascore.boot;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Optional;
import java.util.Queue;
import net.fabricmc.loader.api.Version;
import oas.dreyka.oascore.boot.TestLogs;
import oas.dreyka.oascore.boot.report.InstallProblem;
import oas.dreyka.oascore.boot.report.InstallProblem.Kind;
import oas.dreyka.oascore.boot.report.InstallProblem.Minimum;
import oas.dreyka.oascore.boot.report.InstallProblem.Violation;
import oas.dreyka.oascore.boot.report.InstallReport;
import oas.dreyka.oascore.boot.report.TestProblems;
import oas.dreyka.oascore.boot.text.BootText;
import org.junit.jupiter.api.Test;
import org.slf4j.event.Level;
import org.slf4j.event.SubstituteLoggingEvent;

/** Checks the lines the install problems leave in the log. */
class LaunchReportLogTest {
    @Test
    void writesOneEnglishLinePerTargetAndItsViolations() throws Exception {
        InstallProblem fabricApi = TestProblems.missingFabricApi(List.of("OasCore", "OasCore Test A"));
        InstallProblem api = new InstallProblem("oascore_fixture_api", "OasCore Test API", Kind.TOO_OLD,
            Optional.of(Version.parse("1.0.0")), Optional.of(new Minimum(Version.parse("2.0.0"), false)),
            List.of("OasCore Test B"), List.of(new Violation("OasCore Test C", "~1.5")),
            "https://modrinth.com/mods?q=oascore_fixture_api");

        List<String> lines = LaunchReportLog.lines(new InstallReport(List.of(fabricApi, api)), BootText.english());

        assertEquals(List.of(
            "OasCore stopped the game before it loaded: some mods need something that is missing or too old.",
            "Fabric API: not installed. Minimum version: 0.155.3. Needed by: OasCore, OasCore Test A. Download: https://modrinth.com/mod/fabric-api",
            "OasCore Test API: version too old. Installed version: 1.0.0, minimum version: 2.0.0. Needed by: OasCore Test B. Download: https://modrinth.com/mods?q=oascore_fixture_api",
            "  OasCore Test C asks for ~1.5",
            "Install what is listed above, then start the server again."), lines);
    }

    @Test
    void writeSendsEveryLineToTheErrorLogger() throws Exception {
        InstallReport report = new InstallReport(List.of(TestProblems.missingFabricApi(List.of("OasCore"))));
        Queue<SubstituteLoggingEvent> events = new ArrayDeque<>();

        LaunchReportLog.write(report, TestLogs.recording(events));

        assertEquals(List.of(
            "OasCore stopped the game before it loaded: some mods need something that is missing or too old.",
            "Fabric API: not installed. Minimum version: 0.155.3. Needed by: OasCore. Download: https://modrinth.com/mod/fabric-api",
            "Install what is listed above, then start the server again."),
            events.stream().map(SubstituteLoggingEvent::getMessage).toList());
        assertEquals(List.of(Level.ERROR), events.stream().map(SubstituteLoggingEvent::getLevel).distinct().toList());
    }
}
