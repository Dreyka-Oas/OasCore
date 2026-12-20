package oas.dreyka.oascore.client.platform;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import oas.dreyka.oascore.config.sync.payload.OasPacket;
import oas.dreyka.oascore.config.sync.payload.PacketKind;
import oas.dreyka.oascore.platform.ServerNetwork;

/** Packets on the client side. Every loader has its own class of this name. */
public final class ClientNetwork {
    private ClientNetwork() {
    }

    public static boolean canSend(PacketKind<?> kind) {
        ClientPacketListener listener = Minecraft.getInstance().getConnection();
        return listener != null && ServerNetwork.hasMod(listener.getConnection());
    }

    public static void send(OasPacket packet) {
        ServerNetwork.sendToServer(packet);
    }
}
