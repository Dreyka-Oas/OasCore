package oas.dreyka.oascore.client.screen.model;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import oas.dreyka.oascore.api.option.FlagLine;
import oas.dreyka.oascore.api.option.FlagsOption;
import oas.dreyka.oascore.config.sync.payload.schema.OptionSchema;

/** The text of one line of a FlagsOption, read and written by the screen, which may not have the option itself. */
public final class FlagTexts {
    private FlagTexts() {
    }

    public static boolean isInherited(String text) {
        return text.equals(FlagsOption.INHERITED);
    }

    public static Set<String> blocked(String text, List<String> flags) {
        Set<String> named = Set.of(text.split(","));
        Set<String> blocked = new LinkedHashSet<>(flags);
        if (!named.contains(FlagsOption.ALL)) {
            blocked.retainAll(named);
        }
        return blocked;
    }

    /** Letting everything in is an exception to a parent: a line without one goes back to having no flags. */
    public static String text(Set<String> blocked, OptionSchema line) {
        if (blocked.isEmpty()) {
            return line.line().map(FlagLine::parent).orElse("").isEmpty() ? FlagsOption.INHERITED : FlagsOption.NONE;
        }
        return blocked.size() == line.choices().size()
            ? FlagsOption.ALL
            : String.join(",", line.choices().stream().filter(blocked::contains).toList());
    }
}
