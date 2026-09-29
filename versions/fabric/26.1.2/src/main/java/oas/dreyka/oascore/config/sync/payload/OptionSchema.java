package oas.dreyka.oascore.config.sync.payload;

import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record OptionSchema(String key, String category, String categoryTitle, boolean display, Kind kind,
                           String name, String tooltip, String defaultText, String currentText, String min,
                           String max, int maxLength, List<String> choices, List<String> choiceNames) {
    public static final StreamCodec<FriendlyByteBuf, OptionSchema> CODEC =
        StreamCodec.ofMember(OptionSchema::write, OptionSchema::read);

    public OptionSchema {
        choices = List.copyOf(choices);
        choiceNames = List.copyOf(choiceNames);
    }

    public boolean bounded() {
        return !min.isEmpty() && !max.isEmpty();
    }

    public OptionSchema withCurrent(String text) {
        return new OptionSchema(key, category, categoryTitle, display, kind, name, tooltip, defaultText, text, min,
            max, maxLength, choices, choiceNames);
    }

    private void write(FriendlyByteBuf buffer) {
        buffer.writeUtf(key);
        buffer.writeUtf(category);
        buffer.writeUtf(categoryTitle);
        buffer.writeBoolean(display);
        buffer.writeUtf(kind.name());
        buffer.writeUtf(name);
        buffer.writeUtf(tooltip);
        buffer.writeUtf(defaultText);
        buffer.writeUtf(currentText);
        buffer.writeUtf(min);
        buffer.writeUtf(max);
        buffer.writeVarInt(maxLength);
        buffer.writeCollection(choices, FriendlyByteBuf::writeUtf);
        buffer.writeCollection(choiceNames, FriendlyByteBuf::writeUtf);
    }

    private static OptionSchema read(FriendlyByteBuf buffer) {
        return new OptionSchema(buffer.readUtf(), buffer.readUtf(), buffer.readUtf(), buffer.readBoolean(),
            Kind.valueOf(buffer.readUtf()), buffer.readUtf(), buffer.readUtf(), buffer.readUtf(), buffer.readUtf(),
            buffer.readUtf(), buffer.readUtf(), buffer.readVarInt(), buffer.readList(FriendlyByteBuf::readUtf),
            buffer.readList(FriendlyByteBuf::readUtf));
    }

    public enum Kind {
        BOOL,
        INTEGER,
        DECIMAL,
        TEXT,
        CHOICE
    }
}
