package oas.dreyka.oascore.client.platform;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import oas.dreyka.oascore.config.sync.payload.OasPacket;
import oas.dreyka.oascore.config.sync.payload.PacketKind;
import oas.dreyka.oascore.config.sync.payload.Payloads;
import oas.dreyka.oascore.platform.ServerNetwork;

/** Packets on the client side. 1.20.1 has no payload type, packets are plain buffers under a name. */
public final class ClientNetwork {
    private ClientNetwork() {
    }

    public static void register(PacketFromServer receiver) {
        Payloads.all().stream().filter(PacketKind::toClient).forEach(kind ->
            ClientPlayNetworking.registerGlobalReceiver(ServerNetwork.name(kind), (client, listener, buffer, sender) -> {
                // Read here, on the network thread: the buffer is released as soon as this method returns.
                OasPacket packet = kind.codec().decode(buffer);
                client.execute(() -> receiver.receive(listener, packet));
            }));
    }

    public static boolean canSend(PacketKind<?> kind) {
        return ClientPlayNetworking.canSend(ServerNetwork.name(kind));
    }

    public static void send(OasPacket packet) {
        ClientPlayNetworking.send(ServerNetwork.name(packet.kind()), ServerNetwork.written(packet, packet.kind()));
    }
}
