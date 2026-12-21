package oas.dreyka.oascore.api.option;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Stream;
import oas.dreyka.oascore.api.option.list.IdEntries;
import oas.dreyka.oascore.config.InputForms;
import oas.dreyka.oascore.config.Slot;
import oas.dreyka.oascore.config.flags.FlagMaps;
import oas.dreyka.oascore.config.flags.FlagWords;

/**
 * What is blocked, line by line: each id or group has its own set of flags, or none and then follows its parent. A flag
 * in the set is blocked. An empty set is not the same as no set: that line lets in what its parent blocks.
 *
 * <p>The screen edits one line at a time, so two operators never undo each other and no edit outgrows a packet.
 */
public final class FlagsOption<E extends Enum<E>> extends Option<Map<String, Set<E>>> {
    /** The text of a line with no flags of its own. */
    public static final String INHERITED = FlagWords.INHERITED;
    public static final String NONE = FlagWords.NONE;
    public static final String ALL = FlagWords.ALL;
    /** The longest text a packet string carries is 32767. */
    static final int LONGEST_MAP_TEXT = 32_000;

    private final FlagWords<E> words;
    private final FlagMaps<E> maps;
    private final List<FlagLine> groups;
    private final Supplier<List<FlagLine>> ids;

    public FlagsOption(String key, Class<E> type, List<FlagLine> groups, Supplier<List<FlagLine>> ids, Slot<Map<String, Set<E>>> slot) {
        super(key, Map.of(), slot);
        this.words = new FlagWords<>(type);
        this.maps = new FlagMaps<>(words);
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
        return words.names();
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
        return flags.isEmpty() ? NONE : String.join(",", words.written(flags));
    }

    @Override
    public Parsed<Map<String, Set<E>>> acceptPart(Map<String, Set<E>> value, String part, String text) {
        if (part.isEmpty()) {
            return accept(text);
        }
        if (lines().stream().noneMatch(line -> line.key().equals(part))) {
            return Parsed.refused(Refusal.of(Refusal.Reason.UNKNOWN_OPTION));
        }
        Optional<Map<String, Set<E>>> changed = maps.withLine(value, part, text);
        if (changed.isEmpty()) {
            return Parsed.refused(Refusal.of(Refusal.Reason.UNKNOWN_CHOICE));
        }
        return check(changed.get()).map(Parsed::<Map<String, Set<E>>>refused).orElseGet(() -> Parsed.accepted(changed.get()));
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
        return InputForms.tooLong(format(value).length(), LONGEST_MAP_TEXT);
    }

    @Override
    public Map<String, Set<E>> clamp(Map<String, Set<E>> value) {
        if (check(value).isEmpty()) {
            return value;
        }
        JsonObject kept = maps.firstLines(value, LONGEST_MAP_TEXT);
        return fromJson(kept).orElseThrow();
    }

    @Override
    public JsonElement toJson(Map<String, Set<E>> value) {
        return maps.toJson(value);
    }

    @Override
    public Optional<Map<String, Set<E>>> fromJson(JsonElement element) {
        return maps.fromJson(element, this::fullKey);
    }

    private String fullKey(String typed) {
        boolean whole = typed.contains(":") || groups.stream().anyMatch(group -> group.key().equals(typed));
        return whole ? typed : IdEntries.DEFAULT_NAMESPACE + typed;
    }

    /** The flags these words ask for: "all", "!spawner" for all but that one, or their names. Empty when one is unknown. */
    public Optional<Set<E>> flags(Collection<String> words) {
        return this.words.flags(words);
    }
}
