package oas.dreyka.oascore.config.sync.payload.schema;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import oas.dreyka.oascore.api.option.FlagLine;
import oas.dreyka.oascore.api.option.ListOption;
import oas.dreyka.oascore.api.option.list.IdKind;
import oas.dreyka.oascore.api.option.list.ListFlavour;
import oas.dreyka.oascore.config.EditKey;

/** The choices, or what else this kind needs: a client that does not know the kind reads a list of texts all the same. */
final class KindShape {
    private KindShape() {
    }

    static List<String> of(OptionSchema option) {
        return switch (option.kind()) {
            case LIST -> List.of(option.listFlavour().map(Enum::name).orElse(""), option.idKind().map(Enum::name).orElse(""),
                Integer.toString(option.maxEntries()));
            case FLAGS -> {
                FlagLine line = option.line().orElseThrow();
                yield Stream.concat(Stream.of(line.parent(), line.nameKey()), option.choices().stream()).toList();
            }
            case BOOL, INTEGER, DECIMAL, TEXT, CHOICE -> option.choices();
        };
    }

    /** The option read with its shape put back in place, empty when the shape does not fit its kind. */
    static Optional<OptionSchema> read(OptionSchema read, List<String> shape) {
        return switch (read.kind()) {
            case LIST -> list(read, shape);
            case FLAGS -> flags(read, shape);
            case BOOL, INTEGER, DECIMAL, TEXT, CHOICE -> Optional.of(read);
        };
    }

    private static Optional<OptionSchema> list(OptionSchema read, List<String> shape) {
        if (shape.size() != 3) {
            return Optional.empty();
        }
        Optional<ListFlavour> flavour = OptionSchema.named(ListFlavour.values(), shape.get(0));
        Optional<IdKind> ids = shape.get(1).isEmpty() ? Optional.empty() : OptionSchema.named(IdKind.values(), shape.get(1));
        if (flavour.isEmpty() || (!shape.get(1).isEmpty() && ids.isEmpty())) {
            return Optional.empty();
        }
        try {
            int most = Integer.parseInt(shape.get(2));
            if (most < 1 || most > ListOption.MOST_ENTRIES) {
                return Optional.empty();
            }
            return Optional.of(new OptionSchema(read.key(), read.category(), read.categoryTitle(), read.display(), read.kind(),
                read.name(), read.tooltip(), read.defaultText(), read.currentText(), read.min(), read.max(), read.maxLength(),
                List.of(), read.choiceNames(), flavour, ids, most, Optional.empty()));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private static Optional<OptionSchema> flags(OptionSchema read, List<String> shape) {
        if (shape.size() < 2) {
            return Optional.empty();
        }
        FlagLine line = new FlagLine(EditKey.of(read.key()).part(), shape.get(0), shape.get(1), read.category());
        return Optional.of(new OptionSchema(read.key(), read.category(), read.categoryTitle(), read.display(), read.kind(),
            read.name(), read.tooltip(), read.defaultText(), read.currentText(), read.min(), read.max(), read.maxLength(),
            shape.subList(2, shape.size()), read.choiceNames(), read.listFlavour(), read.idKind(), read.maxEntries(),
            Optional.of(line)));
    }
}
