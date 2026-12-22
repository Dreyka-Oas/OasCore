package oas.dreyka.oascore.config.sync.payload;

import oas.dreyka.oascore.config.sync.payload.wire.WireCodec;

/** Packet that asks the server for its rules, to show them on the screen. */
public record OpenScreenRequestPayload() implements OasPacket {
    public static final OpenScreenRequestPayload INSTANCE = new OpenScreenRequestPayload();
    public static final WireCodec<OpenScreenRequestPayload> CODEC = WireCodec.of((buffer, request) -> {
    }, buffer -> INSTANCE);
    public static final PacketKind<OpenScreenRequestPayload> KIND =
        PacketKind.toServer("open_screen", OpenScreenRequestPayload.class, CODEC);

    @Override
    public PacketKind<OpenScreenRequestPayload> kind() {
        return KIND;
    }
}
