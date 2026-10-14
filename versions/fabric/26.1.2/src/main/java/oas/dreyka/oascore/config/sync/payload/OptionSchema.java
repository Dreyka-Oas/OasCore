package oas.dreyka.oascore.config.sync.payload;

import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import oas.dreyka.oascore.api.option.ListOption;
import oas.dreyka.oascore.api.option.list.IdKind;
import oas.dreyka.oascore.api.option.list.ListFlavour;

public record OptionSchema(String key, String category, String categoryTitle, boolean display, Kind kind,
                           String name, String tooltip, String defaultText, String currentText, String min,
                           String max, int maxLength, List<String> choices, List<String> choiceNames,
                           Optional<ListFlavour> listFlavour, Optional<IdKind> idKind, int maxEntries) {
    public static final StreamCodec<FriendlyByteBuf, List<OptionSchema>> KNOWN_LIST_CODEC =
        StreamCodec.of(OptionSchema::writeAll, OptionSchema::readKnown);
    private static final StreamCodec<ByteBuf, List<String>> TEXTS =
        ByteBufCodecs.STRING_UTF8.apply(Payloads.list());

    public OptionSchema {
        choices = List.copyOf(choices);
        choiceNames = List.copyOf(choiceNames);
    }

    public OptionSchema(String key, String category, String categoryTitle, boolean display, Kind kind, String name,
                        String tooltip, String defaultText, String currentText, String min, String max, int maxLength,
                        List<String> choices, List<String> choiceNames) {
        this(key, category, categoryTitle, display, kind, name, tooltip, defaultText, currentText, min, max, maxLength,
            choices, choiceNames, Optional.empty(), Optional.empty(), 0);
    }

    public boolean bounded() {
        return !min.isEmpty() && !max.isEmpty();
    }

    public OptionSchema withCurrent(String text) {
        return new OptionSchema(key, category, categoryTitle, display, kind, name, tooltip, defaultText, text, min,
            max, maxLength, choices, choiceNames, listFlavour, idKind, maxEntries);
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
        TEXTS.encode(buffer, kind == Kind.LIST ? listShape() : choices);
        TEXTS.encode(buffer, choiceNames);
    }

    private List<String> listShape() {
        return List.of(listFlavour.map(Enum::name).orElse(""), idKind.map(Enum::name).orElse(""), Integer.toString(maxEntries));
    }

    private static void writeAll(FriendlyByteBuf buffer, List<OptionSchema> options) {
        ByteBufCodecs.writeCount(buffer, options.size(), Payloads.MAX_ENTRIES);
        options.forEach(option -> option.write(buffer));
    }

    private static List<OptionSchema> readKnown(FriendlyByteBuf buffer) {
        int count = Payloads.readCount(buffer);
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
        OptionSchema read = new OptionSchema(key, category, categoryTitle, display, kind.get(), name, tooltip,
            defaultText, currentText, min, max, maxLength, choices, choiceNames);
        return kind.get() == Kind.LIST ? read.withListShape(choices) : Optional.of(read);
    }

    private Optional<OptionSchema> withListShape(List<String> shape) {
        if (shape.size() != 3) {
            return Optional.empty();
        }
        Optional<ListFlavour> flavour = named(ListFlavour.values(), shape.get(0));
        Optional<IdKind> ids = shape.get(1).isEmpty() ? Optional.empty() : named(IdKind.values(), shape.get(1));
        if (flavour.isEmpty() || (!shape.get(1).isEmpty() && ids.isEmpty())) {
            return Optional.empty();
        }
        try {
            int most = Integer.parseInt(shape.get(2));
            if (most < 1 || most > ListOption.MOST_ENTRIES) {
                return Optional.empty();
            }
            return Optional.of(new OptionSchema(key, category, categoryTitle, display, kind, name, tooltip, defaultText,
                currentText, min, max, maxLength, List.of(), choiceNames, flavour, ids, most));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private static <E extends Enum<E>> Optional<E> named(E[] values, String name) {
        return Arrays.stream(values).filter(value -> value.name().equals(name)).findFirst();
    }

    public enum Kind {
        BOOL,
        INTEGER,
        DECIMAL,
        TEXT,
        CHOICE,
        LIST;

        private static Optional<Kind> named(String name) {
            return OptionSchema.named(values(), name);
        }
    }
}
