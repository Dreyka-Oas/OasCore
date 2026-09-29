package oas.dreyka.oascore.config.sync.payload;

import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record ModSchema(String modId, String name, List<OptionSchema> options) {
    public static final StreamCodec<FriendlyByteBuf, ModSchema> CODEC = StreamCodec.composite(
        ByteBufCodecs.STRING_UTF8, ModSchema::modId,
        ByteBufCodecs.STRING_UTF8, ModSchema::name,
        OptionSchema.CODEC.apply(ByteBufCodecs.list()), ModSchema::options,
        ModSchema::new);

    public ModSchema {
        options = List.copyOf(options);
    }

    public ModSchema withCurrent(String key, String text) {
        return new ModSchema(modId, name, options.stream()
            .map(option -> option.key().equals(key) ? option.withCurrent(text) : option)
            .toList());
    }
}
