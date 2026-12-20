package oas.dreyka.oascore.platform;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import oas.dreyka.oascore.config.sync.payload.PacketKind;

/** Tells Fabric how to read and write a packet. The two registries were renamed in 26.1. */
final class PayloadTypes {
    private PayloadTypes() {
    }

    static void register(PacketKind<?> kind) {
        var registry = kind.toClient() ? PayloadTypeRegistry.clientboundPlay() : PayloadTypeRegistry.serverboundPlay();
        registry.register(WrappedPacket.typeOf(kind), WrappedPacket.codec(kind));
    }
}
