package oas.dreyka.oascore.boot.report;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.VersionParsingException;
import net.fabricmc.loader.api.metadata.version.VersionPredicate;

/** Download links, needs and installed mods for the tests of the install report. */
final class TestRequirements {
    static final DownloadLinks LINKS = new DownloadLinks(Map.of(
        "fabric-api", new DownloadLinks.KnownTarget("Fabric API", "https://modrinth.com/mod/fabric-api"),
        "java", new DownloadLinks.KnownTarget("Java", "https://adoptium.net/")));

    private TestRequirements() {
    }

    static InstallProblem only(InstallReport report) {
        assertEquals(1, report.problems().size(), report.problems().toString());
        return report.problems().get(0);
    }

    static Requirement need(String target, String requester, String... predicates) {
        List<VersionPredicate> parsed = Arrays.stream(predicates).map(TestRequirements::predicate).toList();
        return new Requirement(target, parsed, requester);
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
