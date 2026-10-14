package oas.dreyka.oascore.config.sync.payload;

import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;
import java.util.List;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import oas.dreyka.oascore.api.option.ListOption;

public final class Payloads {
    public static final int PROTOCOL = 1;
    static final int MAX_ENTRIES = ListOption.MOST_ENTRIES;

    private Payloads() {
    }

    public static void register() {
        PayloadTypeRegistry.clientboundPlay().register(RuleValuesPayload.TYPE, RuleValuesPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(RulesSchemaPayload.TYPE, RulesSchemaPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(EditResultPayload.TYPE, EditResultPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(OpenScreenRequestPayload.TYPE, OpenScreenRequestPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(EditRulePayload.TYPE, EditRulePayload.CODEC);
    }

    static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("oascore", path + "_v" + PROTOCOL);
    }

    static <B extends ByteBuf, V> StreamCodec.CodecOperation<B, V, List<V>> list() {
        return element -> counted(ByteBufCodecs.<B, V>list(MAX_ENTRIES).apply(element));
    }

    static <B extends ByteBuf, T> StreamCodec<B, T> counted(StreamCodec<B, T> codec) {
        return StreamCodec.of(codec::encode, buffer -> {
            int start = buffer.readerIndex();
            readCount(buffer);
            buffer.readerIndex(start);
            return codec.decode(buffer);
        });
    }

    static int readCount(ByteBuf buffer) {
        int count = ByteBufCodecs.readCount(buffer, MAX_ENTRIES);
        if (count < 0) {
            throw new DecoderException(count + " is not a count of elements");
        }
        return count;
    }
}
