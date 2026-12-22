package oas.dreyka.oascore.config.sync.payload;

import java.util.List;
import oas.dreyka.oascore.config.sync.payload.schema.ModSchema;
import oas.dreyka.oascore.config.sync.payload.wire.WireCodec;
import oas.dreyka.oascore.config.sync.payload.wire.WireLists;

/** Packet that describes the rules for the screen and says whether the player may edit them. */
public record RulesSchemaPayload(boolean canEdit, List<ModSchema> mods) implements OasPacket {
    private static final WireCodec<List<ModSchema>> MODS = WireLists.list(ModSchema.CODEC);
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
