package oas.dreyka.oascore.config.sync;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;

public final class EditPermission {
    private EditPermission() {
    }

    public static boolean canEdit(MinecraftServer server, ServerPlayer player) {
        return server.isSingleplayerOwner(player.nameAndId())
            || player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
    }
}
