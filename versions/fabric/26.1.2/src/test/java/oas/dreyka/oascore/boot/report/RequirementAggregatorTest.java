package oas.dreyka.oascore.boot.report;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.VersionParsingException;
import net.fabricmc.loader.api.metadata.version.VersionPredicate;
import oas.dreyka.oascore.boot.report.InstallProblem.Kind;
import org.junit.jupiter.api.Test;

class RequirementAggregatorTest {
    static final DownloadLinks LINKS = new DownloadLinks(Map.of(
        "fabric-api", new DownloadLinks.KnownTarget("Fabric API", "https://modrinth.com/mod/fabric-api"),
        "java", new DownloadLinks.KnownTarget("Java", "https://adoptium.net/")));
    private final RequirementAggregator aggregator = new RequirementAggregator(LINKS);

    @Test
    void metMinimumReportsNothing() {
        InstallReport report = aggregator.aggregate(List.of(need("api", "Alpha", ">=1.5.0")), installed("api", "2.0.0"));
        assertTrue(report.problems().isEmpty());
    }

    @Test
    void highestMinimumIsRetainedOnOneRow() {
        InstallReport report = aggregator.aggregate(
            List.of(need("api", "Alpha", ">=1.5.0"), need("api", "Bravo", ">=2.0.0")), installed("api", "1.0.0"));
        InstallProblem problem = only(report);
        assertEquals(Kind.TOO_OLD, problem.kind());
        assertEquals("2.0.0", problem.minimum().orElseThrow().version().getFriendlyString());
        assertEquals(List.of("Alpha", "Bravo"), problem.requesters());
    }

    @Test
    void strictMinimumBeatsInclusiveAtTheSameVersion() {
        InstallReport report = aggregator.aggregate(
            List.of(need("api", "Alpha", ">=2.0.0"), need("api", "Bravo", ">2.0.0")), installed("api", "2.0.0"));
        assertTrue(only(report).minimum().orElseThrow().exclusive());
        InstallReport reversed = aggregator.aggregate(
            List.of(need("api", "Bravo", ">2.0.0"), need("api", "Alpha", ">=2.0.0")), installed("api", "2.0.0"));
        assertTrue(only(reversed).minimum().orElseThrow().exclusive());
    }

    @Test
    void minimumDoesNotDependOnTheOrderOfTheRequirements() {
        assertSameMinimumBothWays(">=2.0", ">=2.0.0");
        assertSameMinimumBothWays(">2.0", ">2.0.0");
        assertSameMinimumBothWays(">=1.5.0+build.7", ">=1.5.0+build.2");
        assertSameMinimumBothWays(">=2.0", ">2.0.0");
    }

    private void assertSameMinimumBothWays(String first, String second) {
        String forward = shownMinimum(need("api", "Alpha", first), need("api", "Bravo", second));
        String backward = shownMinimum(need("api", "Bravo", second), need("api", "Alpha", first));
        assertEquals(forward, backward, first + " and " + second);
    }

    private String shownMinimum(Requirement... requirements) {
        InstallProblem.Minimum minimum = only(aggregator.aggregate(List.of(requirements), installed("api", "1.0.0"))).minimum().orElseThrow();
        return (minimum.exclusive() ? ">" : ">=") + minimum.version().getFriendlyString();
    }

    @Test
    void rangeTildeCaretUpperAndExactAreCheckedAlone() {
        assertEquals(Kind.DOES_NOT_FIT, only(aggregator.aggregate(List.of(need("api", "Alpha", ">=1.0.0 <2.0.0")), installed("api", "2.1.0"))).kind());
        assertEquals(Kind.DOES_NOT_FIT, only(aggregator.aggregate(List.of(need("api", "Alpha", "~1.0")), installed("api", "1.1.0"))).kind());
        assertEquals(Kind.DOES_NOT_FIT, only(aggregator.aggregate(List.of(need("api", "Alpha", "^1.2.0")), installed("api", "2.0.0"))).kind());
        assertEquals(Kind.DOES_NOT_FIT, only(aggregator.aggregate(List.of(need("api", "Alpha", "<2.0.0")), installed("api", "2.0.0"))).kind());
        assertEquals(Kind.DOES_NOT_FIT, only(aggregator.aggregate(List.of(need("api", "Alpha", "=1.0.0")), installed("api", "1.0.1"))).kind());
    }

    @Test
    void violationNamesTheModThatImposesIt() {
        InstallProblem problem = only(aggregator.aggregate(
            List.of(need("api", "Alpha", ">=1.0.0"), need("api", "Bravo", "~1.0")), installed("api", "1.1.0")));
        assertEquals(1, problem.violations().size());
        assertEquals("Bravo", problem.violations().getFirst().requesterName());
        assertTrue(problem.violations().getFirst().constraint().contains("1.0"));
    }

    @Test
    void orArrayPassesWhenOneSideFits() {
        List<Requirement> either = List.of(need("api", "Alpha", ">=3.0.0", "<1.0.0"));
        assertTrue(aggregator.aggregate(either, installed("api", "0.5.0")).problems().isEmpty());
        assertEquals(Kind.DOES_NOT_FIT, only(aggregator.aggregate(either, installed("api", "2.0.0"))).kind());
    }

    @Test
    void missingTargetKeepsMinimumRequestersAndKnownName() {
        InstallProblem problem = only(aggregator.aggregate(List.of(need("fabric-api", "Alpha", ">=0.155.3")), id -> Optional.empty()));
        assertEquals(Kind.MISSING, problem.kind());
        assertEquals("Fabric API", problem.targetName());
        assertEquals("0.155.3", problem.minimum().orElseThrow().version().getFriendlyString());
        assertEquals("https://modrinth.com/mod/fabric-api", problem.link());
        assertTrue(problem.installed().isEmpty());
    }

    @Test
    void anyVersionOnlyNeedsThePresence() {
        assertTrue(aggregator.aggregate(List.of(need("api", "Alpha", "*")), installed("api", "0.0.1")).problems().isEmpty());
        InstallProblem problem = only(aggregator.aggregate(List.of(need("api", "Alpha", "*")), id -> Optional.empty()));
        assertEquals(Kind.MISSING, problem.kind());
        assertTrue(problem.minimum().isEmpty());
    }

    @Test
    void tooOldKeepsTheViolationsToo() {
        InstallProblem problem = only(aggregator.aggregate(
            List.of(need("api", "Alpha", ">=2.0.0"), need("api", "Bravo", "~1.0")), installed("api", "1.1.0")));
        assertEquals(Kind.TOO_OLD, problem.kind());
        assertEquals("Bravo", problem.violations().getFirst().requesterName());
    }

    @Test
    void theJavaRowNamesOnlyTheModsWhoseJavaNeedIsNotMet() {
        InstallProblem problem = only(aggregator.aggregate(
            List.of(need("java", "OasCore", ">=27"), need("java", "OasCore Test Java", ">=28")), installed("java", "27")));
        assertEquals(Kind.TOO_OLD, problem.kind());
        assertEquals(List.of("OasCore Test Java"), problem.requesters());
    }

    private static InstallProblem only(InstallReport report) {
        assertEquals(1, report.problems().size(), report.problems().toString());
        return report.problems().getFirst();
    }

    static Requirement need(String target, String requester, String... predicates) {
        return new Requirement(target, Arrays.stream(predicates).map(RequirementAggregatorTest::predicate).toList(), requester);
    }

    static VersionPredicate predicate(String text) {
        try {
            return VersionPredicate.parse(text);
        } catch (VersionParsingException e) {
            throw new IllegalArgumentException(text, e);
        }
    }

    static Function<String, Optional<ModFacts>> installed(String id, String version) {
        return target -> target.equals(id) ? facts(id, id, version) : Optional.empty();
    }

    static Optional<ModFacts> facts(String id, String name, String version) {
        try {
            return Optional.of(new ModFacts(id, name, Version.parse(version), Optional.empty()));
        } catch (VersionParsingException e) {
            throw new IllegalArgumentException(version, e);
        }
    }
}
