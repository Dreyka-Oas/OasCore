package oas.dreyka.oascore.client.screen;

import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import oas.dreyka.oascore.api.option.list.IdKind;
import oas.dreyka.oascore.game.Names;

/** The ids the running game knows for a kind. */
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
            .map(Names::of).collect(Collectors.toUnmodifiableSet());
    }

    private static Set<String> fromWorld(ResourceKey<?> registry) {
        var connection = Minecraft.getInstance().getConnection();
        return connection == null ? Set.of() : connection.registryAccess().registries()
            .filter(entry -> entry.key().equals(registry)).findFirst()
            .map(entry -> names(entry.value().keySet())).orElse(Set.of());
    }

    private static Set<String> names(Set<?> ids) {
        return ids.stream().map(Object::toString).collect(Collectors.toUnmodifiableSet());
    }
}
