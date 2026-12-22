package oas.dreyka.oascore.boot.report;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.loader.api.metadata.ModDependency.Kind;

/** Collects what OasCore and the mods using it ask for, minus what Fabric already checks. */
public final class RequirementReader {
    public static final String OASCORE_ID = "oascore";
    private static final Set<String> CHECKED_BY_FABRIC = Set.of("minecraft", "fabricloader");
    private static final Set<Kind> READ_KINDS = EnumSet.of(Kind.DEPENDS, Kind.RECOMMENDS);

    private RequirementReader() {
    }

    public static List<Requirement> read(Collection<CheckedMod> mods) {
        List<Requirement> requirements = new ArrayList<>();
        for (CheckedMod mod : mods) {
            if (isChecked(mod)) {
                mod.dependencies().stream()
                    .filter(dependency -> READ_KINDS.contains(dependency.kind()))
                    .filter(dependency -> !CHECKED_BY_FABRIC.contains(dependency.targetId()))
                    .map(dependency -> new Requirement(dependency.targetId(), dependency.anyOf(), mod.name()))
                    .forEach(requirements::add);
            }
        }
        return requirements;
    }

    private static boolean isChecked(CheckedMod mod) {
        return mod.id().equals(OASCORE_ID) || mod.dependencies().stream()
            .anyMatch(dependency -> READ_KINDS.contains(dependency.kind()) && dependency.targetId().equals(OASCORE_ID));
    }
}
