package oas.dreyka.oascore.boot;

import java.util.ArrayList;
import java.util.List;
import oas.dreyka.oascore.boot.report.InstallProblem;
import oas.dreyka.oascore.boot.report.InstallReport;
import oas.dreyka.oascore.boot.text.BootKeys;
import oas.dreyka.oascore.boot.text.BootText;
import oas.dreyka.oascore.boot.text.ProblemText;
import org.slf4j.Logger;

/** Writes the problems of the install to the log. */
public final class LaunchReportLog {
    private LaunchReportLog() {
    }

    public static void write(InstallReport report, Logger logger) {
        lines(report, BootText.english()).forEach(logger::error);
    }

    public static List<String> lines(InstallReport report, BootText text) {
        List<String> lines = new ArrayList<>();
        lines.add(text.template(BootKeys.LOG_HEADER));
        lines.addAll(problemLines(report, text));
        lines.add(text.template(BootKeys.LOG_FOOTER));
        return lines;
    }

    public static List<String> problemLines(InstallReport report, BootText text) {
        List<String> lines = new ArrayList<>();
        for (InstallProblem problem : report.problems()) {
            List<String> row = new ArrayList<>(facts(problem, text));
            row.add(text.format(BootKeys.LOG_LINK, problem.link()));
            lines.add(String.join(". ", row));
            violations(problem, text).forEach(violation -> lines.add("  " + violation));
        }
        return lines;
    }

    /** What is wrong, the versions at stake and who needs the mod, one text each. */
    public static List<String> facts(InstallProblem problem, BootText text) {
        List<String> facts = new ArrayList<>();
        facts.add(text.format(BootKeys.ROW, problem.targetName(), text.template(BootKeys.kind(problem.kind()))));
        ProblemText.versions(problem).ifPresent(versions -> facts.add(versions.format(text)));
        facts.add(text.format(BootKeys.NEEDED_BY, ProblemText.requesters(problem)));
        return facts;
    }

    public static List<String> violations(InstallProblem problem, BootText text) {
        return problem.violations().stream()
            .map(violation -> text.format(BootKeys.VIOLATION, violation.requesterName(), violation.constraint()))
            .toList();
    }
}
