package oas.dreyka.oascore.boot.report;

import java.util.List;

/** Every problem found in the install. */
public record InstallReport(List<InstallProblem> problems) {
    public InstallReport {
        problems = List.copyOf(problems);
    }

    public boolean hasProblems() {
        return !problems.isEmpty();
    }
}
