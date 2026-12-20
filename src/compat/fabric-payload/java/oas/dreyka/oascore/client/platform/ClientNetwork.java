package oas.dreyka.oascore.client.platform;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import oas.dreyka.oascore.config.sync.payload.OasPacket;
import oas.dreyka.oascore.config.sync.payload.PacketKind;
import oas.dreyka.oascore.config.sync.payload.Payloads;
import oas.dreyka.oascore.platform.WrappedPacket;

/** Packets on the client side. Every loader has its own class of this name. */
public final class ClientNetwork {
    private ClientNetwork() {
    }

    public static void register(PacketFromServer receiver) {
        Payloads.all().stream().filter(PacketKind::toClient).forEach(kind ->
            ClientPlayNetworking.registerGlobalReceiver(WrappedPacket.typeOf(kind), (wrapped, context) ->
                receiver.receive(context.player().connection, wrapped.packet())));
    }

    public static boolean canSend(PacketKind<?> kind) {
        return ClientPlayNetworking.canSend(WrappedPacket.typeOf(kind));
    }

    public static void send(OasPacket packet) {
        ClientPlayNetworking.send(new WrappedPacket(packet));
    }
}
