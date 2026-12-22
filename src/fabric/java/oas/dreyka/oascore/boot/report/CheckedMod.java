package oas.dreyka.oascore.boot.report;

import java.util.List;
import net.fabricmc.loader.api.metadata.ModDependency;
import net.fabricmc.loader.api.metadata.version.VersionPredicate;

/** A mod and what it depends on, as the check reads them. */
public record CheckedMod(String id, String name, List<Dependency> dependencies) {
    public CheckedMod {
        dependencies = List.copyOf(dependencies);
    }

    public record Dependency(ModDependency.Kind kind, String targetId, List<VersionPredicate> anyOf) {
        public Dependency {
            anyOf = List.copyOf(anyOf);
        }
    }
}
