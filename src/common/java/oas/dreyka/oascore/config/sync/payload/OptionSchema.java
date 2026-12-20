package oas.dreyka.oascore.config.sync.payload;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.network.FriendlyByteBuf;
import oas.dreyka.oascore.api.option.FlagLine;
import oas.dreyka.oascore.api.option.ListOption;
import oas.dreyka.oascore.api.option.list.IdKind;
import oas.dreyka.oascore.api.option.list.ListFlavour;
import oas.dreyka.oascore.config.EditKey;

public record OptionSchema(String key, String category, String categoryTitle, boolean display, Kind kind,
                           String name, String tooltip, String defaultText, String currentText, String min,
                           String max, int maxLength, List<String> choices, List<String> choiceNames,
                           Optional<ListFlavour> listFlavour, Optional<IdKind> idKind, int maxEntries, Optional<FlagLine> line) {
    public static final WireCodec<List<OptionSchema>> KNOWN_LIST_CODEC =
        WireCodec.of(OptionSchema::writeAll, OptionSchema::readKnown);
    private static final WireCodec<List<String>> TEXTS = Payloads.texts();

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
        TEXTS.encode(buffer, shape());
        TEXTS.encode(buffer, choiceNames);
    }

    /** The choices, or what else this kind needs: a client that does not know the kind reads a list of texts all the same. */
    private List<String> shape() {
        return switch (kind) {
            case LIST -> listShape();
            case FLAGS -> flagsShape(line.orElseThrow());
            case BOOL, INTEGER, DECIMAL, TEXT, CHOICE -> choices;
        };
    }

    private List<String> flagsShape(FlagLine line) {
        return Stream.concat(Stream.of(line.parent(), line.nameKey()), choices.stream()).toList();
    }

    private List<String> listShape() {
        return List.of(listFlavour.map(Enum::name).orElse(""), idKind.map(Enum::name).orElse(""), Integer.toString(maxEntries));
    }

    private static void writeAll(FriendlyByteBuf buffer, List<OptionSchema> options) {
        Payloads.writeCount(buffer, options.size());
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
        return switch (kind.get()) {
            case LIST -> read.withListShape(choices);
            case FLAGS -> read.withFlagsShape(choices);
            case BOOL, INTEGER, DECIMAL, TEXT, CHOICE -> Optional.of(read);
        };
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
                currentText, min, max, maxLength, List.of(), choiceNames, flavour, ids, most, Optional.empty()));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private Optional<OptionSchema> withFlagsShape(List<String> shape) {
        if (shape.size() < 2) {
            return Optional.empty();
        }
        FlagLine read = new FlagLine(EditKey.of(key).part(), shape.get(0), shape.get(1), category);
        return Optional.of(new OptionSchema(key, category, categoryTitle, display, kind, name, tooltip, defaultText,
            currentText, min, max, maxLength, shape.subList(2, shape.size()), choiceNames, listFlavour, idKind, maxEntries,
            Optional.of(read)));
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
        LIST,
        FLAGS;

        private static Optional<Kind> named(String name) {
            return OptionSchema.named(values(), name);
        }
    }
}
