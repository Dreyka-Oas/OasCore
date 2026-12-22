package oas.dreyka.oascore.boot.report;

import static oas.dreyka.oascore.boot.report.TestRequirements.LINKS;
import static oas.dreyka.oascore.boot.report.TestRequirements.installed;
import static oas.dreyka.oascore.boot.report.TestRequirements.need;
import static oas.dreyka.oascore.boot.report.TestRequirements.only;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

/** Checks that the highest minimum version wins in any order. */
class MinimumOrderTest {
    private final RequirementAggregator aggregator = new RequirementAggregator(LINKS);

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
        InstallReport report = aggregator.aggregate(List.of(requirements), installed("api", "1.0.0"));
        InstallProblem.Minimum minimum = only(report).minimum().orElseThrow();
        return (minimum.exclusive() ? ">" : ">=") + minimum.version().getFriendlyString();
    }
}
