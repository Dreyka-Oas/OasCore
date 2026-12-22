package oas.dreyka.oascore.boot.report;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.metadata.version.VersionComparisonOperator;
import net.fabricmc.loader.api.metadata.version.VersionPredicate;
import oas.dreyka.oascore.boot.report.InstallProblem.Minimum;

/** What one mod asks of another. */
public record Requirement(String targetId, List<VersionPredicate> anyOf, String requesterName) {
    public Requirement {
        anyOf = List.copyOf(anyOf);
    }

    public Optional<Minimum> simpleMinimum() {
        if (anyOf.size() != 1) {
            return Optional.empty();
        }
        Collection<? extends VersionPredicate.PredicateTerm> terms = anyOf.get(0).getTerms();
        if (terms.isEmpty() || !terms.stream().allMatch(Requirement::isLowerBound)) {
            return Optional.empty();
        }
        return terms.stream()
            .map(term -> new Minimum(term.getReferenceVersion(), term.getOperator() == VersionComparisonOperator.GREATER))
            .reduce(Minimum::higher);
    }

    public boolean isSimple() {
        return isPresenceOnly() || simpleMinimum().isPresent();
    }

    public boolean acceptsAny(Version version) {
        return anyOf.isEmpty() || anyOf.stream().anyMatch(predicate -> predicate.test(version));
    }

    public String describe() {
        return anyOf.stream().map(Object::toString).collect(Collectors.joining(" || "));
    }

    private boolean isPresenceOnly() {
        return anyOf.isEmpty() || anyOf.stream().anyMatch(predicate -> predicate.getTerms().isEmpty());
    }

    private static boolean isLowerBound(VersionPredicate.PredicateTerm term) {
        return term.getOperator() == VersionComparisonOperator.GREATER_EQUAL
            || term.getOperator() == VersionComparisonOperator.GREATER;
    }
}
