package oas.dreyka.oascore.config.sync.payload;

import io.netty.buffer.ByteBuf;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record RuleValuesPayload(String modId, Map<String, String> values) implements CustomPacketPayload {
    public static final Type<RuleValuesPayload> TYPE = new Type<>(Payloads.id("rule_values"));
    public static final StreamCodec<ByteBuf, RuleValuesPayload> CODEC = StreamCodec.composite(
        ByteBufCodecs.STRING_UTF8, RuleValuesPayload::modId,
        Payloads.counted(ByteBufCodecs.<ByteBuf, String, String, Map<String, String>>map(LinkedHashMap::new,
            ByteBufCodecs.STRING_UTF8, ByteBufCodecs.STRING_UTF8, Payloads.MAX_ENTRIES)), RuleValuesPayload::values,
        RuleValuesPayload::new);

    public RuleValuesPayload {
        values = Collections.unmodifiableMap(new LinkedHashMap<>(values));
    }

    @Override
    public Type<RuleValuesPayload> type() {
        return TYPE;
    }
}
