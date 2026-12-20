package oas.dreyka.oascore.game;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;

/** Names written namespace:path. The class holding them was renamed in 1.21.11. */
public final class Names {
    private Names() {
    }

    public static ResourceLocation of(String name) {
        ResourceLocation parsed = ResourceLocation.tryParse(name);
        if (parsed == null) {
            throw new IllegalArgumentException(name + " is not a namespace:path name");
        }
        return parsed;
    }

    public static String of(ResourceKey<?> key) {
        return key.location().toString();
    }
}
