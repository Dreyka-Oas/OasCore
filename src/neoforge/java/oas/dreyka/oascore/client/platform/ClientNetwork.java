package oas.dreyka.oascore.client.platform;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import oas.dreyka.oascore.config.sync.payload.OasPacket;
import oas.dreyka.oascore.config.sync.payload.PacketKind;
import oas.dreyka.oascore.platform.WrappedPacket;

/** Packets on the client side. Every loader has its own class of this name. */
public final class ClientNetwork {
    private ClientNetwork() {
    }

    public static boolean canSend(PacketKind<?> kind) {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        return connection != null && connection.hasChannel(WrappedPacket.typeOf(kind));
    }

    /** The packet of the game itself: the NeoForge helper for this moved to another class in 1.21.8. */
    public static void send(OasPacket packet) {
        Minecraft.getInstance().getConnection().send(new ServerboundCustomPayloadPacket(new WrappedPacket(packet)));
    }
}
