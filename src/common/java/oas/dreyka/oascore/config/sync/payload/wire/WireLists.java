package oas.dreyka.oascore.config.sync.payload.wire;

import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;

/** The rules the lists of OasCore follow on the wire. */
public final class WireLists {
    public static final int MAX_ENTRIES = 100_000;
    // A claimed size is not trusted to reserve memory: a packet of a few bytes could ask for a huge list.
    private static final int MOST_RESERVED = 256;
    private static final int BITS_PER_COUNT_BYTE = 7;
    private static final String TOO_MANY = " elements exceeded max size of: ";

    private WireLists() {
    }

    public static WireCodec<List<String>> texts() {
        return list(WireCodec.of((buffer, text) -> buffer.writeUtf(text), FriendlyByteBuf::readUtf));
    }

    public static <T> WireCodec<List<T>> list(WireCodec<T> element) {
        return WireCodec.of(
            (buffer, values) -> {
                writeCount(buffer, values.size());
                values.forEach(value -> element.encode(buffer, value));
            },
            buffer -> {
                int count = readCount(buffer);
                List<T> values = new ArrayList<>(Math.min(count, MOST_RESERVED));
                for (int index = 0; index < count; index++) {
                    values.add(element.decode(buffer));
                }
                return values;
            });
    }

    /** Bytes a count takes: seven bits of it in each. */
    public static int countSize(int count) {
        int size = 1;
        for (int rest = count >>> BITS_PER_COUNT_BYTE; rest != 0; rest >>>= BITS_PER_COUNT_BYTE) {
            size++;
        }
        return size;
    }

    public static void writeCount(FriendlyByteBuf buffer, int count) {
        if (count > MAX_ENTRIES) {
            throw new EncoderException(count + TOO_MANY + MAX_ENTRIES);
        }
        buffer.writeVarInt(count);
    }

    public static int readCount(FriendlyByteBuf buffer) {
        int count = buffer.readVarInt();
        if (count < 0) {
            throw new DecoderException(count + " is not a count of elements");
        }
        if (count > MAX_ENTRIES) {
            throw new DecoderException(count + TOO_MANY + MAX_ENTRIES);
        }
        return count;
    }
}
