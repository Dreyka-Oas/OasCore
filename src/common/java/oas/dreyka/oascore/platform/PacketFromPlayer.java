package oas.dreyka.oascore.platform;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import oas.dreyka.oascore.config.sync.payload.OasPacket;

/** Takes a packet a player sent, on the server thread. */
@FunctionalInterface
public interface PacketFromPlayer {
    void receive(MinecraftServer server, ServerPlayer player, OasPacket packet);
}
