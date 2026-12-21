package oas.dreyka.oascore.config.sync.payload.wire;

import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.network.FriendlyByteBuf;

// How one value is written to and read from a packet. Minecraft 1.20.1 has no StreamCodec, so the wire format is
// described here once, and each version only wraps it. The bytes are the same on every version and every loader.
public interface WireCodec<T> {
    void encode(FriendlyByteBuf buffer, T value);

    T decode(FriendlyByteBuf buffer);

    static <T> WireCodec<T> of(BiConsumer<FriendlyByteBuf, T> writer, Function<FriendlyByteBuf, T> reader) {
        return new WireCodec<>() {
            @Override
            public void encode(FriendlyByteBuf buffer, T value) {
                writer.accept(buffer, value);
            }

            @Override
            public T decode(FriendlyByteBuf buffer) {
                return reader.apply(buffer);
            }
        };
    }
}
