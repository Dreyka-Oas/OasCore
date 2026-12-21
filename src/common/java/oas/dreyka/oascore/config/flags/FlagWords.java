package oas.dreyka.oascore.config.flags;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/** The words a set of flags is written with: their names, "all", or "!name" for all but that one. */
public final class FlagWords<E extends Enum<E>> {
    public static final String INHERITED = "inherited";
    public static final String NONE = "none";
    public static final String ALL = "all";
    private static final String BUT = "!";

    private final Class<E> type;

    public FlagWords(Class<E> type) {
        this.type = type;
    }

    public List<String> names() {
        return Arrays.stream(type.getEnumConstants()).map(FlagWords::name).toList();
    }

    /** The flags these words ask for. Empty when one is unknown. */
    public Optional<Set<E>> flags(Collection<String> words) {
        Set<E> flags = EnumSet.noneOf(type);
        Set<E> spared = EnumSet.noneOf(type);
        for (String typed : words) {
            String word = typed.strip().toLowerCase(Locale.ROOT);
            boolean but = word.startsWith(BUT);
            if (word.equals(ALL) || but) {
                flags.addAll(EnumSet.allOf(type));
            }
            if (word.equals(ALL)) {
                continue;
            }
            Optional<E> flag = Arrays.stream(type.getEnumConstants())
                .filter(constant -> name(constant).equals(but ? word.substring(BUT.length()) : word))
                .findFirst();
            if (flag.isEmpty()) {
                return Optional.empty();
            }
            (but ? spared : flags).add(flag.get());
        }
        flags.removeAll(spared);
        return Optional.of(Collections.unmodifiableSet(flags));
    }

    public List<String> written(Set<E> flags) {
        return flags.size() == type.getEnumConstants().length
            ? List.of(ALL)
            : flags.stream().sorted().map(FlagWords::name).collect(Collectors.toList());
    }

    private static String name(Enum<?> flag) {
        return flag.name().toLowerCase(Locale.ROOT);
    }
}
