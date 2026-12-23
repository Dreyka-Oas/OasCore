package oas.dreyka.oascore.game;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.entity.player.Player;

/** What OasCore asks about a player. */
public final class Players {
    private Players() {
    }

    public static boolean isOperator(Player player) {
        return player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
    }

    public static boolean hasLevel(Player player, int level) {
        return player.permissions().hasPermission(new Permission.HasCommandLevel(PermissionLevel.byId(level)));
    }

    public static boolean ownsTheWorld(MinecraftServer server, ServerPlayer player) {
        return server.isSingleplayerOwner(player.nameAndId());
    }

    public static String name(ServerPlayer player) {
        return player.nameAndId().name();
    }

    public static String language(ServerPlayer player) {
        return player.clientInformation().language();
    }
}
