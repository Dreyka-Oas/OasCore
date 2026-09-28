package oas.dreyka.oascore.boot.report;

import java.util.List;
import net.fabricmc.loader.api.metadata.ModDependency;
import net.fabricmc.loader.api.metadata.version.VersionPredicate;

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
