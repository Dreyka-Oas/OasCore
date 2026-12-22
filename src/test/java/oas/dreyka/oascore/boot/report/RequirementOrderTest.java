package oas.dreyka.oascore.boot.report;

import static oas.dreyka.oascore.boot.report.TestRequirements.LINKS;
import static oas.dreyka.oascore.boot.report.TestRequirements.facts;
import static oas.dreyka.oascore.boot.report.TestRequirements.installed;
import static oas.dreyka.oascore.boot.report.TestRequirements.need;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import oas.dreyka.oascore.boot.report.InstallProblem.Kind;
import oas.dreyka.oascore.boot.report.InstallProblem.Violation;
import org.junit.jupiter.api.Test;

/** Checks that problems read in the same order however the mods are found. */
class RequirementOrderTest {
    private final RequirementAggregator aggregator = new RequirementAggregator(LINKS);

    @Test
    void requestersReadInNameOrderWhateverTheDiscoveryOrder() {
        InstallReport report = aggregator.aggregate(List.of(need("api", "OasCore Test B", ">=2.0.0"),
            need("api", "oasCore Test A", ">=2.0.0"), need("api", "Bravo", ">=1.5.0")), installed("api", "1.0.0"));
        assertEquals(List.of("Bravo", "oasCore Test A", "OasCore Test B"), report.problems().get(0).requesters());
    }

    @Test
    void javaRowComesFirstThenNamesInOrder() {
        Function<String, Optional<ModFacts>> world = id -> switch (id) {
            case "java" -> facts("java", "Java", "25");
            case "zulu" -> facts("zulu", "Zulu", "1.0.0");
            case "alpha" -> facts("alpha", "alpha tools", "1.0.0");
            default -> Optional.empty();
        };
        InstallReport report = aggregator.aggregate(List.of(
            need("zulu", "Mod", ">=2.0.0"), need("alpha", "Mod", ">=2.0.0"), need("java", "Mod", ">=26")), world);
        assertEquals(List.of("java", "alpha", "zulu"), report.problems().stream().map(InstallProblem::targetId).toList());
        assertEquals(Kind.TOO_OLD, report.problems().get(0).kind());
        assertEquals("https://adoptium.net/", report.problems().get(0).link());
    }

    @Test
    void violationsReadInRequesterThenConstraintOrderWhateverTheDiscoveryOrder() {
        List<Requirement> discovered = List.of(need("api", "Zulu", "~1.0"), need("api", "alpha", "<2.0.0"),
            need("api", "Zulu", "^1.2.0"), need("api", "Mike", "=1.0.0"));
        List<Violation> expected = List.of(new Violation("alpha", "<2.0.0"), new Violation("Mike", "=1.0.0"),
            new Violation("Zulu", "^1.2.0"), new Violation("Zulu", "~1.0"));
        assertEquals(expected, aggregator.aggregate(discovered, installed("api", "2.0.0")).problems().get(0).violations());
        assertEquals(expected, aggregator.aggregate(backwards(discovered), installed("api", "2.0.0")).problems().get(0).violations());
    }

    @Test
    void requestersNamedAlikeButForCaseReadTheSameWhateverTheDiscoveryOrder() {
        List<Requirement> discovered = List.of(need("api", "alpha", "<2.0.0"), need("api", "Alpha", "<2.0.0"));
        InstallProblem forward = aggregator.aggregate(discovered, installed("api", "2.0.0")).problems().get(0);
        InstallProblem backward = aggregator.aggregate(backwards(discovered), installed("api", "2.0.0")).problems().get(0);
        assertEquals(List.of("Alpha", "alpha"), forward.requesters());
        assertEquals(forward.requesters(), backward.requesters());
        assertEquals(List.of(new Violation("Alpha", "<2.0.0"), new Violation("alpha", "<2.0.0")), forward.violations());
        assertEquals(forward.violations(), backward.violations());
    }

    @Test
    void rowsNamedAlikeReadTheSameWhateverTheDiscoveryOrder() {
        Function<String, Optional<ModFacts>> world = id -> switch (id) {
            case "b-api" -> facts("b-api", "Shared", "1.0.0");
            case "a-api" -> facts("a-api", "Shared", "1.0.0");
            case "c-api" -> facts("c-api", "shared", "1.0.0");
            default -> Optional.empty();
        };
        List<Requirement> discovered = List.of(need("c-api", "Mod", ">=2.0.0"), need("b-api", "Mod", ">=2.0.0"),
            need("a-api", "Mod", ">=2.0.0"));
        List<String> expected = List.of("a-api", "b-api", "c-api");
        assertEquals(expected, aggregator.aggregate(discovered, world).problems().stream().map(InstallProblem::targetId).toList());
        assertEquals(expected, aggregator.aggregate(backwards(discovered), world).problems().stream().map(InstallProblem::targetId).toList());
    }

    private static <T> List<T> backwards(List<T> values) {
        List<T> copy = new ArrayList<>(values);
        Collections.reverse(copy);
        return copy;
    }
}
