package oas.dreyka.oascore.game;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** What OasCore asks about a player. */
public final class Players {
    private static final int GAMEMASTER = 2;

    private Players() {
    }

    public static boolean isOperator(Player player) {
        return player.hasPermissions(GAMEMASTER);
    }

    public static boolean hasLevel(Player player, int level) {
        return player.hasPermissions(level);
    }

    public static boolean ownsTheWorld(MinecraftServer server, ServerPlayer player) {
        return server.isSingleplayerOwner(player.getGameProfile());
    }

    public static String name(ServerPlayer player) {
        return player.getGameProfile().getName();
    }

    public static String language(ServerPlayer player) {
        return player.clientInformation().language();
    }
}
