package oas.dreyka.oascore.game;

import net.minecraft.server.level.ServerPlayer;

/** The language a player chose. The 1.20.1 server drops it, Forge keeps it. */
final class PlayerLanguage {
    private PlayerLanguage() {
    }

    static String of(ServerPlayer player) {
        return player.getLanguage();
    }
}
