package oas.dreyka.oascore.config.sync.payload;

import oas.dreyka.oascore.config.sync.payload.wire.WireCodec;

// The name of a packet on the network and its wire format.
public record PacketKind<T extends OasPacket>(String path, boolean toClient, Class<T> type, WireCodec<T> codec) {
    static <T extends OasPacket> PacketKind<T> toClient(String path, Class<T> type, WireCodec<T> codec) {
        return new PacketKind<>(versioned(path), true, type, codec);
    }

    static <T extends OasPacket> PacketKind<T> toServer(String path, Class<T> type, WireCodec<T> codec) {
        return new PacketKind<>(versioned(path), false, type, codec);
    }

    private static String versioned(String path) {
        return path + "_v" + Payloads.PROTOCOL;
    }
}
