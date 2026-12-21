package oas.dreyka.oascore.api.option;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import oas.dreyka.oascore.api.option.list.IdEntries;
import oas.dreyka.oascore.config.Slot;

/**
 * What is blocked, line by line: each id or group has its own set of flags, or none and then follows its parent. A flag
 * in the set is blocked. An empty set is not the same as no set: that line lets in what its parent blocks.
 *
 * <p>The screen edits one line at a time, so two operators never undo each other and no edit outgrows a packet.
 */
public final class FlagsOption<E extends Enum<E>> extends Option<Map<String, Set<E>>> {
    /** The text of a line with no flags of its own. */
    public static final String INHERITED = "inherited";
    public static final String NONE = "none";
    public static final String ALL = "all";
    /** The longest text a packet string carries is 32767. */
    static final int LONGEST_MAP_TEXT = 32_000;
    private static final Pattern KEY = Pattern.compile("[a-z0-9_.-]{1,64}(:[a-z0-9_./-]{1,192})?");
    private static final String BUT = "!";

    private final Class<E> type;
    private final List<FlagLine> groups;
    private final Supplier<List<FlagLine>> ids;

    public FlagsOption(String key, Class<E> type, List<FlagLine> groups, Supplier<List<FlagLine>> ids, Slot<Map<String, Set<E>>> slot) {
        super(key, Map.of(), slot);
        this.type = type;
        this.groups = List.copyOf(groups);
        this.ids = ids;
        if (names().isEmpty() || names().stream().anyMatch(List.of(INHERITED, NONE, ALL)::contains)) {
            throw new IllegalArgumentException(key + " needs flags, none of them called " + INHERITED + ", " + NONE + " or " + ALL);
        }
    }

    public Map<String, Set<E>> get() {
        return value();
    }

    /** The groups, then the ids the game knows by now. */
    public List<FlagLine> lines() {
        return Stream.concat(groups.stream(), ids.get().stream()).toList();
    }

    public List<String> names() {
        return Arrays.stream(type.getEnumConstants()).map(FlagsOption::name).toList();
    }

    @Override
    public FlagsOption<E> renamedFrom(String formerKey) {
        addFormerKey(formerKey);
        return this;
    }

    @Override
    public String formatPart(Map<String, Set<E>> value, String part) {
        if (part.isEmpty()) {
            return format(value);
        }
        Set<E> flags = value.get(part);
        if (flags == null) {
            return INHERITED;
        }
        return flags.isEmpty() ? NONE : String.join(",", written(flags));
    }

    @Override
    public Parsed<Map<String, Set<E>>> acceptPart(Map<String, Set<E>> value, String part, String text) {
        if (part.isEmpty()) {
            return accept(text);
        }
        if (lines().stream().noneMatch(line -> line.key().equals(part))) {
            return Parsed.refused(Refusal.of(Refusal.Reason.UNKNOWN_OPTION));
        }
        Map<String, Set<E>> changed = new TreeMap<>(value);
        if (text.equals(INHERITED)) {
            changed.remove(part);
        } else {
            Optional<Set<E>> flags = flags(text.equals(NONE) ? List.of() : List.of(text.split(",")));
            if (flags.isEmpty()) {
                return Parsed.refused(Refusal.of(Refusal.Reason.UNKNOWN_CHOICE));
            }
            changed.put(part, flags.get());
        }
        return check(changed).map(Parsed::<Map<String, Set<E>>>refused)
            .orElseGet(() -> Parsed.accepted(Collections.unmodifiableMap(changed)));
    }

    @Override
    public Parsed<Map<String, Set<E>>> parse(String text) {
        try {
            JsonElement element = JsonParser.parseString(text);
            Optional<Map<String, Set<E>>> read = fromJson(element);
            if (read.isPresent() && read.get().size() == element.getAsJsonObject().size()) {
                return Parsed.accepted(read.get());
            }
        } catch (JsonParseException e) {
            return Parsed.refused(Refusal.of(Refusal.Reason.UNKNOWN_CHOICE));
        }
        return Parsed.refused(Refusal.of(Refusal.Reason.UNKNOWN_CHOICE));
    }

    @Override
    public String format(Map<String, Set<E>> value) {
        return toJson(value).toString();
    }

    @Override
    public Optional<Refusal> check(Map<String, Set<E>> value) {
        return format(value).length() > LONGEST_MAP_TEXT
            ? Optional.of(Refusal.of(Refusal.Reason.TOO_LONG, String.valueOf(LONGEST_MAP_TEXT)))
            : Optional.empty();
    }

    @Override
    public Map<String, Set<E>> clamp(Map<String, Set<E>> value) {
        if (check(value).isEmpty()) {
            return value;
        }
        JsonObject kept = new JsonObject();
        int length = "{}".length();
        for (Map.Entry<String, JsonElement> entry : toJson(value).getAsJsonObject().entrySet()) {
            length += entry.getKey().length() + entry.getValue().toString().length() + "\"\":,".length();
            if (length <= LONGEST_MAP_TEXT) {
                kept.add(entry.getKey(), entry.getValue());
            }
        }
        return fromJson(kept).orElseThrow();
    }

    @Override
    public JsonElement toJson(Map<String, Set<E>> value) {
        JsonObject json = new JsonObject();
        value.forEach((key, flags) -> {
            JsonArray array = new JsonArray();
            written(flags).forEach(array::add);
            json.add(key, array);
        });
        return json;
    }

    /** A line that cannot be read is left out whole: half of its flags would let in what its author blocked. */
    @Override
    public Optional<Map<String, Set<E>>> fromJson(JsonElement element) {
        if (!element.isJsonObject()) {
            return Optional.empty();
        }
        Map<String, Set<E>> read = new TreeMap<>();
        element.getAsJsonObject().entrySet().forEach(entry -> {
            String key = fullKey(entry.getKey().strip().toLowerCase(Locale.ROOT));
            if (KEY.matcher(key).matches()) {
                texts(entry.getValue()).flatMap(this::flags).ifPresent(flags -> read.putIfAbsent(key, flags));
            }
        });
        return Optional.of(Collections.unmodifiableMap(read));
    }

    private String fullKey(String typed) {
        boolean whole = typed.contains(":") || groups.stream().anyMatch(group -> group.key().equals(typed));
        return whole ? typed : IdEntries.DEFAULT_NAMESPACE + typed;
    }

    private static Optional<List<String>> texts(JsonElement element) {
        if (!element.isJsonArray()) {
            return Optional.empty();
        }
        List<String> texts = new ArrayList<>();
        for (JsonElement item : element.getAsJsonArray()) {
            if (!item.isJsonPrimitive()) {
                return Optional.empty();
            }
            texts.add(item.getAsString());
        }
        return Optional.of(texts);
    }

    /** The flags these words ask for: "all", "!spawner" for all but that one, or their names. Empty when one is unknown. */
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

    private List<String> written(Set<E> flags) {
        return flags.size() == type.getEnumConstants().length
            ? List.of(ALL)
            : flags.stream().sorted().map(FlagsOption::name).collect(Collectors.toList());
    }

    private static String name(Enum<?> flag) {
        return flag.name().toLowerCase(Locale.ROOT);
    }
}
