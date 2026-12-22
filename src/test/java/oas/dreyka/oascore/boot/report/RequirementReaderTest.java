package oas.dreyka.oascore.boot.report;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import net.fabricmc.loader.api.metadata.ModDependency.Kind;
import org.junit.jupiter.api.Test;

/** Checks whose needs are read. */
class RequirementReaderTest {
    @Test
    void readsOasModsAndOasCoreOnly() {
        CheckedMod oasCore = mod("oascore", "OasCore", dependency(Kind.RECOMMENDS, "fabric-api", ">=0.155.3"),
            dependency(Kind.DEPENDS, "minecraft", "~26.1.2"));
        CheckedMod slumber = mod("mobslumber", "MobSlumber", dependency(Kind.DEPENDS, "oascore", "*"),
            dependency(Kind.RECOMMENDS, "fabric-api", ">=0.155.3"), dependency(Kind.SUGGESTS, "modmenu", "*"),
            dependency(Kind.DEPENDS, "fabricloader", ">=0.19.5"));
        CheckedMod stranger = mod("stranger", "Stranger", dependency(Kind.DEPENDS, "fabric-api", ">=0.1.0"));

        List<Requirement> requirements = RequirementReader.read(List.of(oasCore, slumber, stranger));

        assertEquals(List.of("OasCore>fabric-api", "MobSlumber>oascore", "MobSlumber>fabric-api"),
            requirements.stream().map(r -> r.requesterName() + ">" + r.targetId()).toList());
    }

    private static CheckedMod mod(String id, String name, CheckedMod.Dependency... dependencies) {
        return new CheckedMod(id, name, List.of(dependencies));
    }

    private static CheckedMod.Dependency dependency(Kind kind, String target, String predicate) {
        return new CheckedMod.Dependency(kind, target, List.of(TestRequirements.predicate(predicate)));
    }
}
