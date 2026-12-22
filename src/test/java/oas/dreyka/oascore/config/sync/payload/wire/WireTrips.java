package oas.dreyka.oascore.config.sync.payload.wire;

import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;

/** Writes a value as for the network and reads it back. */
public final class WireTrips {
    private WireTrips() {
    }

    public static <T> T roundTrip(WireCodec<T> codec, T value) {
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        codec.encode(buffer, value);
        return codec.decode(buffer);
    }
}
