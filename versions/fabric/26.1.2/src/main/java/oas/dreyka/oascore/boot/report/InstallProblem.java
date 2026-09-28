package oas.dreyka.oascore.boot.report;

import java.util.List;
import java.util.Optional;
import net.fabricmc.loader.api.Version;

public record InstallProblem(
    String targetId,
    String targetName,
    Kind kind,
    Optional<Version> installed,
    Optional<Minimum> minimum,
    List<String> requesters,
    List<Violation> violations,
    String link) {

    public InstallProblem {
        requesters = List.copyOf(requesters);
        violations = List.copyOf(violations);
    }

    public enum Kind { MISSING, TOO_OLD, DOES_NOT_FIT }

    public record Violation(String requesterName, String constraint) {
    }

    public record Minimum(Version version, boolean exclusive) {
        public static Optional<Minimum> highest(List<Requirement> group) {
            return group.stream().map(Requirement::simpleMinimum).flatMap(Optional::stream).reduce(Minimum::higher);
        }

        public boolean accepts(Version installed) {
            int comparison = installed.compareTo(version);
            return exclusive ? comparison > 0 : comparison >= 0;
        }

        public Minimum higher(Minimum other) {
            int comparison = version.compareTo(other.version);
            if (comparison != 0) {
                return comparison > 0 ? this : other;
            }
            return exclusive ? this : other;
        }
    }
}
