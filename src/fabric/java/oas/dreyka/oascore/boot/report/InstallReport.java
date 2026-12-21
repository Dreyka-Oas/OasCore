package oas.dreyka.oascore.boot.report;

import java.util.List;

public record InstallReport(List<InstallProblem> problems) {
    public InstallReport {
        problems = List.copyOf(problems);
    }

    public boolean hasProblems() {
        return !problems.isEmpty();
    }
}
