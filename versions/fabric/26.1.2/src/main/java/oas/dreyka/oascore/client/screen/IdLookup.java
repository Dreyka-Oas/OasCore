package oas.dreyka.oascore.client.screen;

import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import oas.dreyka.oascore.api.option.IdKind;

/** The ids this game knows for a kind; empty when it cannot tell, as for biomes outside a world. */
@FunctionalInterface
public interface IdLookup {
    Set<String> ids(IdKind kind);

    static IdLookup game() {
        return kind -> switch (kind) {
            case BLOCK -> names(BuiltInRegistries.BLOCK.keySet());
            case ITEM -> names(BuiltInRegistries.ITEM.keySet());
            case ENTITY -> names(BuiltInRegistries.ENTITY_TYPE.keySet());
            case BIOME -> fromWorld(Registries.BIOME);
            case DIMENSION -> dimensions();
        };
    }

    private static Set<String> dimensions() {
        var connection = Minecraft.getInstance().getConnection();
        return connection == null ? Set.of() : connection.levels().stream()
            .map(level -> level.identifier().toString()).collect(Collectors.toUnmodifiableSet());
    }

    private static <T> Set<String> fromWorld(ResourceKey<? extends Registry<T>> registry) {
        var connection = Minecraft.getInstance().getConnection();
        return connection == null ? Set.of() : connection.registryAccess().lookup(registry)
            .map(found -> names(found.keySet())).orElse(Set.of());
    }

    private static Set<String> names(Set<Identifier> ids) {
        return ids.stream().map(Identifier::toString).collect(Collectors.toUnmodifiableSet());
    }
}
