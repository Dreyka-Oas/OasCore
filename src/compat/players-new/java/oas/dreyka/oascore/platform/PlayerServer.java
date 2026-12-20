package oas.dreyka.oascore.platform;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/** The server a player is on. */
public final class PlayerServer {
    private PlayerServer() {
    }

    public static MinecraftServer of(ServerPlayer player) {
        return player.level().getServer();
    }
}
