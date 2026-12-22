package oas.dreyka.oascore.boot.report;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import net.fabricmc.loader.api.Version;
import oas.dreyka.oascore.boot.report.InstallProblem.Kind;
import oas.dreyka.oascore.boot.report.InstallProblem.Minimum;
import oas.dreyka.oascore.boot.report.InstallProblem.Violation;

/** Groups what the mods ask into one problem for each missing or unfit mod. */
public final class RequirementAggregator {
    public static final String JAVA_ID = "java";
    private static final Comparator<String> NAME_ORDER = Comparator.<String, String>comparing(name -> name.toLowerCase(Locale.ROOT))
        .thenComparing(Comparator.naturalOrder());
    private static final Comparator<InstallProblem> ROW_ORDER = Comparator
        .comparing((InstallProblem problem) -> !problem.targetId().equals(JAVA_ID))
        .thenComparing(InstallProblem::targetName, NAME_ORDER)
        .thenComparing(InstallProblem::targetId);
    private static final Comparator<Violation> VIOLATION_ORDER = Comparator
        .comparing(Violation::requesterName, NAME_ORDER)
        .thenComparing(Violation::constraint);

    private final DownloadLinks links;

    public RequirementAggregator(DownloadLinks links) {
        this.links = links;
    }

    public InstallReport aggregate(List<Requirement> requirements, Function<String, Optional<ModFacts>> installed) {
        Map<String, List<Requirement>> byTarget = new LinkedHashMap<>();
        requirements.forEach(requirement -> byTarget.computeIfAbsent(requirement.targetId(), id -> new ArrayList<>()).add(requirement));
        List<InstallProblem> problems = new ArrayList<>();
        byTarget.forEach((targetId, group) -> check(targetId, group, installed.apply(targetId)).ifPresent(problems::add));
        problems.sort(ROW_ORDER);
        return new InstallReport(problems);
    }

    private Optional<InstallProblem> check(String targetId, List<Requirement> group, Optional<ModFacts> facts) {
        Optional<Minimum> minimum = Minimum.highest(group);
        String name = facts.map(ModFacts::name).or(() -> links.knownName(targetId)).orElse(targetId);
        String link = links.linkFor(targetId, facts.flatMap(ModFacts::homepage));
        if (facts.isEmpty()) {
            return Optional.of(new InstallProblem(targetId, name, Kind.MISSING, Optional.empty(), minimum, requesters(group), List.of(), link));
        }
        Version version = facts.get().version();
        List<Violation> violations = group.stream()
            .filter(requirement -> !requirement.isSimple() && !requirement.acceptsAny(version))
            .map(requirement -> new Violation(requirement.requesterName(), requirement.describe()))
            .sorted(VIOLATION_ORDER)
            .toList();
        boolean tooOld = minimum.filter(retained -> !retained.accepts(version)).isPresent();
        if (!tooOld && violations.isEmpty()) {
            return Optional.empty();
        }
        Kind kind = tooOld ? Kind.TOO_OLD : Kind.DOES_NOT_FIT;
        List<Requirement> unmet = group.stream().filter(requirement -> !requirement.acceptsAny(version)).toList();
        return Optional.of(new InstallProblem(targetId, name, kind, Optional.of(version), minimum, requesters(unmet), violations, link));
    }

    private static List<String> requesters(List<Requirement> group) {
        return group.stream().map(Requirement::requesterName).distinct().sorted(NAME_ORDER).toList();
    }
}
