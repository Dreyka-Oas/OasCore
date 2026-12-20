package oas.dreyka.oascore.config.sync.payload;

import java.util.List;
import net.minecraft.network.FriendlyByteBuf;

public record RulesSchemaPayload(boolean canEdit, List<ModSchema> mods) implements OasPacket {
    private static final WireCodec<List<ModSchema>> MODS = Payloads.list(ModSchema.CODEC);
    public static final WireCodec<RulesSchemaPayload> CODEC = WireCodec.of(
        (buffer, rules) -> {
            buffer.writeBoolean(rules.canEdit);
            MODS.encode(buffer, rules.mods);
        },
        buffer -> new RulesSchemaPayload(buffer.readBoolean(), MODS.decode(buffer)));
    public static final PacketKind<RulesSchemaPayload> KIND =
        PacketKind.toClient("rules_schema", RulesSchemaPayload.class, CODEC);

    public RulesSchemaPayload {
        mods = List.copyOf(mods);
    }

    @Override
    public PacketKind<RulesSchemaPayload> kind() {
        return KIND;
    }
}
