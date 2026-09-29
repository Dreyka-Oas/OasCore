package oas.dreyka.oascore.config.sync.payload;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record EditRulePayload(String modId, String key, String text) implements CustomPacketPayload {
    public static final Type<EditRulePayload> TYPE = new Type<>(Payloads.id("edit_rule"));
    public static final StreamCodec<ByteBuf, EditRulePayload> CODEC = StreamCodec.composite(
        ByteBufCodecs.STRING_UTF8, EditRulePayload::modId,
        ByteBufCodecs.STRING_UTF8, EditRulePayload::key,
        ByteBufCodecs.STRING_UTF8, EditRulePayload::text,
        EditRulePayload::new);

    @Override
    public Type<EditRulePayload> type() {
        return TYPE;
    }
}
