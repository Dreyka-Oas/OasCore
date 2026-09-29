package oas.dreyka.oascore.config.sync.payload;

import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record RulesSchemaPayload(boolean canEdit, List<ModSchema> mods) implements CustomPacketPayload {
    public static final Type<RulesSchemaPayload> TYPE = new Type<>(Payloads.id("rules_schema"));
    public static final StreamCodec<FriendlyByteBuf, RulesSchemaPayload> CODEC = StreamCodec.composite(
        ByteBufCodecs.BOOL, RulesSchemaPayload::canEdit,
        ModSchema.CODEC.apply(ByteBufCodecs.list(Payloads.MAX_ENTRIES)), RulesSchemaPayload::mods,
        RulesSchemaPayload::new);

    public RulesSchemaPayload {
        mods = List.copyOf(mods);
    }

    @Override
    public Type<RulesSchemaPayload> type() {
        return TYPE;
    }
}
