package oas.dreyka.oascore.game;

import net.minecraft.server.level.ServerPlayer;

/** The language a player chose. The 1.20.1 server reads it and drops it, so a mixin keeps it. */
public interface PlayerLanguage {
    String oascore$language();

    static String of(ServerPlayer player) {
        return ((PlayerLanguage) player).oascore$language();
    }
}
