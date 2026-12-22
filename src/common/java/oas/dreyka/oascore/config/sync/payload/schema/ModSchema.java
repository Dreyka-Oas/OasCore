package oas.dreyka.oascore.config.sync.payload.schema;

import java.util.List;
import oas.dreyka.oascore.config.sync.payload.wire.WireCodec;

/** The options of one mod, as the screen draws them. */
public record ModSchema(String modId, String name, List<OptionSchema> options) {
    public static final WireCodec<ModSchema> CODEC = WireCodec.of(
        (buffer, schema) -> {
            buffer.writeUtf(schema.modId).writeUtf(schema.name);
            OptionSchema.KNOWN_LIST_CODEC.encode(buffer, schema.options);
        },
        buffer -> new ModSchema(buffer.readUtf(), buffer.readUtf(), OptionSchema.KNOWN_LIST_CODEC.decode(buffer)));

    public ModSchema {
        options = List.copyOf(options);
    }

    public ModSchema withCurrent(String key, String text) {
        return new ModSchema(modId, name, options.stream()
            .map(option -> option.key().equals(key) ? option.withCurrent(text) : option)
            .toList());
    }
}
