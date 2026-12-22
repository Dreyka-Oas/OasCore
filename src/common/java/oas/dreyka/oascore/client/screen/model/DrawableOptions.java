package oas.dreyka.oascore.client.screen.model;

import java.math.BigDecimal;
import java.util.stream.Stream;
import oas.dreyka.oascore.client.screen.model.list.ListEdit;
import oas.dreyka.oascore.config.sync.ReportedOnce;
import oas.dreyka.oascore.config.sync.payload.schema.ModSchema;
import oas.dreyka.oascore.config.sync.payload.schema.OptionSchema;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Keeps the options the screen can draw and reports each of the others once. */
final class DrawableOptions {
    private static final Logger LOGGER = LoggerFactory.getLogger("OasCore");
    private static final int MAX_DECIMALS = 32;
    private static final String FROM_SERVER = " from the server";
    private static final ReportedOnce LEFT_OUT = new ReportedOnce();

    private DrawableOptions() {
    }

    static void forgetReported() {
        LEFT_OUT.forget();
    }

    static ModSchema keep(ModSchema mod) {
        return new ModSchema(mod.modId(), mod.name(), drawn(mod, FROM_SERVER).options().stream()
            .map(DrawableOptions::asRule)
            .toList());
    }

    static ModSchema drawn(ModSchema mod) {
        return drawn(mod, "");
    }

    private static ModSchema drawn(ModSchema mod, String origin) {
        return new ModSchema(mod.modId(), mod.name(), mod.options().stream()
            .filter(option -> kept(mod.modId(), option, origin))
            .toList());
    }

    private static OptionSchema asRule(OptionSchema option) {
        return new OptionSchema(option.key(), option.category(), option.categoryTitle(), false, option.kind(),
            option.name(), option.tooltip(), option.defaultText(), option.currentText(), option.min(), option.max(),
            option.maxLength(), option.choices(), option.choiceNames(), option.listFlavour(), option.idKind(), option.maxEntries(), option.line());
    }

    private static boolean kept(String modId, OptionSchema option, String origin) {
        if (drawable(option)) {
            return true;
        }
        if (LEFT_OUT.firstTime(modId + "/" + option.key() + origin)) {
            LOGGER.warn("{} option {}{} is left out of the settings screen, the screen cannot draw it",
                modId, option.key(), origin);
        }
        return false;
    }

    private static boolean drawable(OptionSchema option) {
        return switch (option.kind()) {
            case BOOL -> true;
            case LIST -> ListEdit.of(option).isPresent();
            case TEXT -> option.maxLength() >= 1;
            case FLAGS -> option.line().isPresent() && namesEveryChoice(option);
            case CHOICE -> namesEveryChoice(option);
            case INTEGER, DECIMAL -> Stream.of(option.min(), option.max()).allMatch(text -> text.isEmpty() || isNumber(text))
                && isNumber(option.currentText()) && isNumber(option.defaultText());
        };
    }

    private static boolean namesEveryChoice(OptionSchema option) {
        return !option.choices().isEmpty() && option.choiceNames().size() == option.choices().size();
    }

    private static boolean isNumber(String text) {
        try {
            Double.parseDouble(text);
            return new BigDecimal(text).scale() <= MAX_DECIMALS;
        } catch (NumberFormatException notANumber) {
            return false;
        }
    }
}
