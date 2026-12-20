package oas.dreyka.oascore.platform;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import oas.dreyka.oascore.config.sync.payload.OasPacket;
import oas.dreyka.oascore.config.sync.payload.PacketKind;
import oas.dreyka.oascore.config.sync.payload.Payloads;
import oas.dreyka.oascore.game.Names;

/** Packets on the server side. 1.20.1 has no payload type, packets are plain buffers under a name. */
public final class ServerNetwork {
    private ServerNetwork() {
    }

    public static void register(PacketFromPlayer receiver) {
        Payloads.all().stream().filter(kind -> !kind.toClient()).forEach(kind ->
            ServerPlayNetworking.registerGlobalReceiver(name(kind), (server, player, listener, buffer, sender) -> {
                // Read here, on the network thread: the buffer is released as soon as this method returns.
                OasPacket packet = kind.codec().decode(buffer);
                server.execute(() -> receiver.receive(server, player, packet));
            }));
    }

    public static boolean canSend(ServerPlayer player, PacketKind<?> kind) {
        return ServerPlayNetworking.canSend(player, name(kind));
    }

    public static void send(ServerPlayer player, OasPacket packet) {
        ServerPlayNetworking.send(player, name(packet.kind()), written(packet, packet.kind()));
    }

    public static ResourceLocation name(PacketKind<?> kind) {
        return Names.of(Payloads.NAMESPACE + ":" + kind.path());
    }

    public static <T extends OasPacket> FriendlyByteBuf written(OasPacket packet, PacketKind<T> kind) {
        FriendlyByteBuf buffer = PacketByteBufs.create();
        kind.codec().encode(buffer, kind.type().cast(packet));
        return buffer;
    }
}
