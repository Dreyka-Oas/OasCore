package oas.dreyka.oascore.config.sync.payload.schema;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.FriendlyByteBuf;
import oas.dreyka.oascore.api.option.FlagLine;
import oas.dreyka.oascore.api.option.list.IdKind;
import oas.dreyka.oascore.api.option.list.ListFlavour;
import oas.dreyka.oascore.config.EditKey;
import oas.dreyka.oascore.config.sync.payload.wire.WireCodec;
import oas.dreyka.oascore.config.sync.payload.wire.WireLists;

/** One option as the screen draws it, or one line of an option edited line by line. */
public record OptionSchema(String key, String category, String categoryTitle, boolean display, Kind kind,
                           String name, String tooltip, String defaultText, String currentText, String min,
                           String max, int maxLength, List<String> choices, List<String> choiceNames,
                           Optional<ListFlavour> listFlavour, Optional<IdKind> idKind, int maxEntries, Optional<FlagLine> line) {
    public static final WireCodec<List<OptionSchema>> KNOWN_LIST_CODEC =
        WireCodec.of(OptionSchema::writeAll, OptionSchema::readKnown);
    private static final WireCodec<List<String>> TEXTS = WireLists.texts();

    public OptionSchema {
        choices = List.copyOf(choices);
        choiceNames = List.copyOf(choiceNames);
    }

    public OptionSchema(String key, String category, String categoryTitle, boolean display, Kind kind, String name,
                        String tooltip, String defaultText, String currentText, String min, String max, int maxLength,
                        List<String> choices, List<String> choiceNames) {
        this(key, category, categoryTitle, display, kind, name, tooltip, defaultText, currentText, min, max, maxLength,
            choices, choiceNames, Optional.empty(), Optional.empty(), 0, Optional.empty());
    }

    public boolean bounded() {
        return !min.isEmpty() && !max.isEmpty();
    }

    /** The key of the option itself, also on one line of it. */
    public String optionKey() {
        return EditKey.of(key).option();
    }

    public OptionSchema withCurrent(String text) {
        return new OptionSchema(key, category, categoryTitle, display, kind, name, tooltip, defaultText, text, min,
            max, maxLength, choices, choiceNames, listFlavour, idKind, maxEntries, line);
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
        TEXTS.encode(buffer, KindShape.of(this));
        TEXTS.encode(buffer, choiceNames);
    }

    private static void writeAll(FriendlyByteBuf buffer, List<OptionSchema> options) {
        WireLists.writeCount(buffer, options.size());
        options.forEach(option -> option.write(buffer));
    }

    private static List<OptionSchema> readKnown(FriendlyByteBuf buffer) {
        int count = WireLists.readCount(buffer);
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
        if (kind.isEmpty()) {
            return Optional.empty();
        }
        return KindShape.read(new OptionSchema(key, category, categoryTitle, display, kind.get(), name, tooltip,
            defaultText, currentText, min, max, maxLength, choices, choiceNames), choices);
    }

    static <E extends Enum<E>> Optional<E> named(E[] values, String name) {
        return Arrays.stream(values).filter(value -> value.name().equals(name)).findFirst();
    }

    public enum Kind {
        BOOL,
        INTEGER,
        DECIMAL,
        TEXT,
        CHOICE,
        LIST,
        FLAGS;

        private static Optional<Kind> named(String name) {
            return OptionSchema.named(values(), name);
        }
    }
}
