package oas.dreyka.oascore.config.sync.payload;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.network.FriendlyByteBuf;
import oas.dreyka.oascore.config.sync.payload.wire.WireCodec;
import oas.dreyka.oascore.config.sync.payload.wire.WireLists;

/** Packet with the values of the rules in use on the server. */
public record RuleValuesPayload(String modId, Map<String, String> values) implements OasPacket {
    public static final WireCodec<RuleValuesPayload> CODEC = WireCodec.of(RuleValuesPayload::write, RuleValuesPayload::read);
    public static final PacketKind<RuleValuesPayload> KIND =
        PacketKind.toClient("rule_values", RuleValuesPayload.class, CODEC);

    public RuleValuesPayload {
        values = Collections.unmodifiableMap(new LinkedHashMap<>(values));
    }

    @Override
    public PacketKind<RuleValuesPayload> kind() {
        return KIND;
    }

    private static void write(FriendlyByteBuf buffer, RuleValuesPayload payload) {
        buffer.writeUtf(payload.modId);
        WireLists.writeCount(buffer, payload.values.size());
        payload.values.forEach((key, text) -> buffer.writeUtf(key).writeUtf(text));
    }

    private static RuleValuesPayload read(FriendlyByteBuf buffer) {
        String modId = buffer.readUtf();
        int count = WireLists.readCount(buffer);
        Map<String, String> values = new LinkedHashMap<>();
        for (int index = 0; index < count; index++) {
            values.put(buffer.readUtf(), buffer.readUtf());
        }
        return new RuleValuesPayload(modId, values);
    }
}
