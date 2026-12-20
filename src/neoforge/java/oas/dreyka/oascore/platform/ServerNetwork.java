package oas.dreyka.oascore.platform;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import oas.dreyka.oascore.client.platform.PacketFromServer;
import oas.dreyka.oascore.config.sync.payload.OasPacket;
import oas.dreyka.oascore.config.sync.payload.PacketKind;
import oas.dreyka.oascore.config.sync.payload.Payloads;

/** Packets on the server side. Every loader has its own class of this name. */
public final class ServerNetwork {
    private ServerNetwork() {
    }

    /** Optional: a player without the mod can join, and one who has it can join any server. Both run on the main thread. */
    public static void register(RegisterPayloadHandlersEvent event, PacketFromPlayer fromPlayer, PacketFromServer fromServer) {
        PayloadRegistrar registrar = event.registrar(String.valueOf(Payloads.PROTOCOL)).optional();
        for (PacketKind<?> kind : Payloads.all()) {
            if (kind.toClient()) {
                registrar.playToClient(WrappedPacket.typeOf(kind), WrappedPacket.codec(kind),
                    (wrapped, context) -> fromServer.receive(context.connection(), wrapped.packet()));
            } else {
                registrar.playToServer(WrappedPacket.typeOf(kind), WrappedPacket.codec(kind), (wrapped, context) -> {
                    ServerPlayer player = (ServerPlayer) context.player();
                    fromPlayer.receive(PlayerServer.of(player), player, wrapped.packet());
                });
            }
        }
    }

    public static boolean canSend(ServerPlayer player, PacketKind<?> kind) {
        return player.connection.hasChannel(WrappedPacket.typeOf(kind));
    }

    public static void send(ServerPlayer player, OasPacket packet) {
        PacketDistributor.sendToPlayer(player, new WrappedPacket(packet));
    }
}
