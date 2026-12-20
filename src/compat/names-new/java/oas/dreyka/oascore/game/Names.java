package oas.dreyka.oascore.game;

import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

/** Names written namespace:path. The class holding them was renamed in 1.21.11. */
public final class Names {
    private Names() {
    }

    public static Identifier of(String name) {
        Identifier parsed = Identifier.tryParse(name);
        if (parsed == null) {
            throw new IllegalArgumentException(name + " is not a namespace:path name");
        }
        return parsed;
    }

    public static String of(ResourceKey<?> key) {
        return key.identifier().toString();
    }
}
