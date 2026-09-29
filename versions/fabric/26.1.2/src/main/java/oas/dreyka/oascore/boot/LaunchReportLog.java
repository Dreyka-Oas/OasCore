package oas.dreyka.oascore.boot;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;
import net.fabricmc.api.EnvType;
import oas.dreyka.oascore.boot.report.InstallProblem;
import oas.dreyka.oascore.boot.report.InstallReport;
import oas.dreyka.oascore.boot.text.BootKeys;
import oas.dreyka.oascore.boot.text.BootText;
import oas.dreyka.oascore.boot.text.ProblemText;
import org.slf4j.Logger;

public final class LaunchReportLog {
    private LaunchReportLog() {
    }

    public static void write(InstallReport report, Logger logger, EnvType environment) {
        lines(report, BootText.english(), environment).forEach(logger::error);
    }

    public static List<String> lines(InstallReport report, BootText text, EnvType environment) {
        List<String> lines = new ArrayList<>();
        lines.add(text.template(BootKeys.LOG_HEADER));
        for (InstallProblem problem : report.problems()) {
            lines.add(row(problem, text));
            problem.violations().forEach(violation ->
                lines.add("  " + text.format(BootKeys.VIOLATION, violation.requesterName(), violation.constraint())));
        }
        lines.add(text.template(environment == EnvType.SERVER ? BootKeys.LOG_FOOTER : BootKeys.LOG_FOOTER_CLIENT));
        return lines;
    }

    private static String row(InstallProblem problem, BootText text) {
        StringJoiner row = new StringJoiner(". ");
        row.add(text.format(BootKeys.ROW, problem.targetName(), text.template(ProblemText.kindKey(problem.kind()))));
        ProblemText.versions(problem).ifPresent(versions -> row.add(versions.format(text)));
        row.add(text.format(BootKeys.NEEDED_BY, ProblemText.requesters(problem)));
        row.add(text.format(BootKeys.LOG_LINK, problem.link()));
        return row.toString();
    }
}
