package oas.dreyka.oascore.boot.report;

import static oas.dreyka.oascore.boot.report.RequirementAggregatorTest.LINKS;
import static oas.dreyka.oascore.boot.report.RequirementAggregatorTest.facts;
import static oas.dreyka.oascore.boot.report.RequirementAggregatorTest.installed;
import static oas.dreyka.oascore.boot.report.RequirementAggregatorTest.need;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import oas.dreyka.oascore.boot.report.InstallProblem.Kind;
import oas.dreyka.oascore.boot.report.InstallProblem.Violation;
import org.junit.jupiter.api.Test;

class RequirementOrderTest {
    private final RequirementAggregator aggregator = new RequirementAggregator(LINKS);

    @Test
    void requestersReadInNameOrderWhateverTheDiscoveryOrder() {
        InstallReport report = aggregator.aggregate(List.of(need("api", "OasCore Test B", ">=2.0.0"),
            need("api", "oasCore Test A", ">=2.0.0"), need("api", "Bravo", ">=1.0.0")), installed("api", "1.0.0"));
        assertEquals(List.of("Bravo", "oasCore Test A", "OasCore Test B"), report.problems().getFirst().requesters());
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
        assertEquals(Kind.TOO_OLD, report.problems().getFirst().kind());
        assertEquals("https://adoptium.net/", report.problems().getFirst().link());
    }

    @Test
    void violationsReadInRequesterThenConstraintOrderWhateverTheDiscoveryOrder() {
        List<Requirement> discovered = List.of(need("api", "Zulu", "~1.0"), need("api", "alpha", "<2.0.0"),
            need("api", "Zulu", "^1.2.0"), need("api", "Mike", "=1.0.0"));
        List<Violation> expected = List.of(new Violation("alpha", "<2.0.0"), new Violation("Mike", "=1.0.0"),
            new Violation("Zulu", "^1.2.0"), new Violation("Zulu", "~1.0"));
        assertEquals(expected, aggregator.aggregate(discovered, installed("api", "2.0.0")).problems().getFirst().violations());
        assertEquals(expected, aggregator.aggregate(discovered.reversed(), installed("api", "2.0.0")).problems().getFirst().violations());
    }
}
