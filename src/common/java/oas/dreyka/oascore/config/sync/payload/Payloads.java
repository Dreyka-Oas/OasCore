package oas.dreyka.oascore.config.sync.payload;

import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;

// Every packet of OasCore, and the rules its lists follow on the wire.
public final class Payloads {
    public static final int PROTOCOL = 1;
    public static final String NAMESPACE = "oascore";
    static final int MAX_ENTRIES = 100_000;
    // A claimed size is not trusted to reserve memory: a packet of a few bytes could ask for a huge list.
    private static final int MOST_RESERVED = 256;
    private static final int BITS_PER_COUNT_BYTE = 7;
    private static final String TOO_MANY = " elements exceeded max size of: ";

    private Payloads() {
    }

    public static List<PacketKind<?>> all() {
        return List.of(RuleValuesPayload.KIND, RulesSchemaPayload.KIND, EditResultPayload.KIND,
            OpenScreenRequestPayload.KIND, EditRulePayload.KIND);
    }

    static WireCodec<List<String>> texts() {
        return list(WireCodec.of((buffer, text) -> buffer.writeUtf(text), FriendlyByteBuf::readUtf));
    }

    static <T> WireCodec<List<T>> list(WireCodec<T> element) {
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

    static void writeCount(FriendlyByteBuf buffer, int count) {
        if (count > MAX_ENTRIES) {
            throw new EncoderException(count + TOO_MANY + MAX_ENTRIES);
        }
        buffer.writeVarInt(count);
    }

    static int readCount(FriendlyByteBuf buffer) {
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
