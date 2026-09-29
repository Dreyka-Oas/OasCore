package oas.dreyka.oascore.config.sync.payload;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record OpenScreenRequestPayload() implements CustomPacketPayload {
    public static final OpenScreenRequestPayload INSTANCE = new OpenScreenRequestPayload();
    public static final Type<OpenScreenRequestPayload> TYPE = new Type<>(Payloads.id("open_screen"));
    public static final StreamCodec<ByteBuf, OpenScreenRequestPayload> CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<OpenScreenRequestPayload> type() {
        return TYPE;
    }
}
