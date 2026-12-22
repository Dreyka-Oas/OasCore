package oas.dreyka.oascore.config.sync;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import oas.dreyka.oascore.game.Players;

/** Who may change the rules of a server. */
public final class EditPermission {
    private EditPermission() {
    }

    public static boolean canEdit(MinecraftServer server, ServerPlayer player) {
        return Players.ownsTheWorld(server, player) || Players.isOperator(player);
    }
}
