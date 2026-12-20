package oas.dreyka.oascore.platform;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import oas.dreyka.oascore.config.sync.payload.OasPacket;
import oas.dreyka.oascore.config.sync.payload.PacketKind;
import oas.dreyka.oascore.config.sync.payload.Payloads;

/** Packets on the server side. Every loader has its own class of this name. */
public final class ServerNetwork {
    private ServerNetwork() {
    }

    public static void register(PacketFromPlayer receiver) {
        Payloads.all().forEach(PayloadTypes::register);
        Payloads.all().stream().filter(kind -> !kind.toClient()).forEach(kind ->
            ServerPlayNetworking.registerGlobalReceiver(WrappedPacket.typeOf(kind), (wrapped, context) ->
                receiver.receive(context.server(), context.player(), wrapped.packet())));
    }

    public static boolean canSend(ServerPlayer player, PacketKind<?> kind) {
        return ServerPlayNetworking.canSend(player, WrappedPacket.typeOf(kind));
    }

    public static void send(ServerPlayer player, OasPacket packet) {
        ServerPlayNetworking.send(player, new WrappedPacket(packet));
    }
}
