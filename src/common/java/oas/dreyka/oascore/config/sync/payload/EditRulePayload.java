package oas.dreyka.oascore.config.sync.payload;

import oas.dreyka.oascore.config.sync.payload.wire.WireCodec;

/** Packet with the edit of a rule by a player. */
public record EditRulePayload(String modId, String key, String text) implements OasPacket {
    public static final WireCodec<EditRulePayload> CODEC = WireCodec.of(
        (buffer, edit) -> buffer.writeUtf(edit.modId).writeUtf(edit.key).writeUtf(edit.text),
        buffer -> new EditRulePayload(buffer.readUtf(), buffer.readUtf(), buffer.readUtf()));
    public static final PacketKind<EditRulePayload> KIND =
        PacketKind.toServer("edit_rule", EditRulePayload.class, CODEC);

    @Override
    public PacketKind<EditRulePayload> kind() {
        return KIND;
    }
}
