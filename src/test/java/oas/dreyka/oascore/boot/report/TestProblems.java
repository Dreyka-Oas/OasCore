package oas.dreyka.oascore.boot.report;

import java.util.List;
import java.util.Optional;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.VersionParsingException;
import oas.dreyka.oascore.boot.report.InstallProblem.Kind;
import oas.dreyka.oascore.boot.report.InstallProblem.Minimum;

/** Install problems ready for the tests. */
public final class TestProblems {
    private TestProblems() {
    }

    public static InstallProblem missingFabricApi(List<String> neededBy) throws VersionParsingException {
        return new InstallProblem("fabric-api", "Fabric API", Kind.MISSING, Optional.empty(),
            Optional.of(new Minimum(Version.parse("0.155.3"), false)), neededBy, List.of(),
            "https://modrinth.com/mod/fabric-api");
    }
}
