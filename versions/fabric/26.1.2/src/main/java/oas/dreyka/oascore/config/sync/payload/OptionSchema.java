package oas.dreyka.oascore.config.sync.payload;

import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record OptionSchema(String key, String category, String categoryTitle, boolean display, Kind kind,
                           String name, String tooltip, String defaultText, String currentText, String min,
                           String max, int maxLength, List<String> choices, List<String> choiceNames) {
    public static final StreamCodec<FriendlyByteBuf, List<OptionSchema>> KNOWN_LIST_CODEC =
        StreamCodec.of(OptionSchema::writeAll, OptionSchema::readKnown);
    private static final StreamCodec<ByteBuf, List<String>> TEXTS =
        ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list(Payloads.MAX_ENTRIES));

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
        TEXTS.encode(buffer, choices);
        TEXTS.encode(buffer, choiceNames);
    }

    private static void writeAll(FriendlyByteBuf buffer, List<OptionSchema> options) {
        ByteBufCodecs.writeCount(buffer, options.size(), Payloads.MAX_ENTRIES);
        options.forEach(option -> option.write(buffer));
    }

    private static List<OptionSchema> readKnown(FriendlyByteBuf buffer) {
        int count = ByteBufCodecs.readCount(buffer, Payloads.MAX_ENTRIES);
        List<OptionSchema> known = new ArrayList<>();
        for (int index = 0; index < count; index++) {
            read(buffer).ifPresent(known::add);
        }
        return known;
    }

    private static Optional<OptionSchema> read(FriendlyByteBuf buffer) {
        String key = buffer.readUtf();
        String category = buffer.readUtf();
        String categoryTitle = buffer.readUtf();
        boolean display = buffer.readBoolean();
        Optional<Kind> kind = Kind.named(buffer.readUtf());
        String name = buffer.readUtf();
        String tooltip = buffer.readUtf();
        String defaultText = buffer.readUtf();
        String currentText = buffer.readUtf();
        String min = buffer.readUtf();
        String max = buffer.readUtf();
        int maxLength = buffer.readVarInt();
        List<String> choices = TEXTS.decode(buffer);
        List<String> choiceNames = TEXTS.decode(buffer);
        return kind.map(known -> new OptionSchema(key, category, categoryTitle, display, known, name, tooltip,
            defaultText, currentText, min, max, maxLength, choices, choiceNames));
    }

    public enum Kind {
        BOOL,
        INTEGER,
        DECIMAL,
        TEXT,
        CHOICE;

        private static Optional<Kind> named(String name) {
            return Arrays.stream(values()).filter(kind -> kind.name().equals(name)).findFirst();
        }
    }
}
