package oas.dreyka.oascore.api.option;

import com.google.gson.JsonElement;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Pattern;
import oas.dreyka.oascore.config.Slot;

/** One setting: its key, its default, its current value, and how a text becomes a value. */
public abstract sealed class Option<T> permits BoolOption, IntOption, DoubleOption, TextOption, ChoiceOption, ListOption,
    FlagsOption {
    private static final Pattern KEY = Pattern.compile("[a-z][a-zA-Z0-9]*");
    private static final Pattern FORMER_KEY = Pattern.compile("[A-Za-z][A-Za-z0-9_.-]*");

    private final String key;
    private final T defaultValue;
    private final Slot<T> slot;
    private final List<String> formerKeys = new CopyOnWriteArrayList<>();

    Option(String key, T defaultValue, Slot<T> slot) {
        requireCamelCase(key);
        this.key = key;
        this.defaultValue = Objects.requireNonNull(defaultValue, () -> key + ": default cannot be null");
        this.slot = requireMatching(key, this.defaultValue, slot);
    }

    public String key() {
        return key;
    }

    public T defaultValue() {
        return defaultValue;
    }

    public T value() {
        return slot.current();
    }

    public String defaultText() {
        return format(defaultValue);
    }

    public void onChange(Runnable listener) {
        slot.listen(listener);
    }

    public List<String> formerKeys() {
        return List.copyOf(formerKeys);
    }

    public Optional<Range> range() {
        return Optional.empty();
    }

    public final Parsed<T> accept(String text) {
        Parsed<T> parsed = parse(text);
        if (!parsed.isAccepted()) {
            return parsed;
        }
        return check(parsed.value()).map(Parsed::<T>refused).orElse(parsed);
    }

    /** The text of one line of the value, for an option edited line by line. An empty part is the whole value. */
    public String formatPart(T value, String part) {
        return part.isEmpty() ? format(value) : "";
    }

    /** The whole value once this line of it holds that text. */
    public Parsed<T> acceptPart(T value, String part, String text) {
        return part.isEmpty() ? accept(text) : Parsed.refused(Refusal.of(Refusal.Reason.UNKNOWN_OPTION));
    }

    public abstract Option<T> renamedFrom(String formerKey);

    public abstract Parsed<T> parse(String text);

    public abstract String format(T value);

    public abstract Optional<Refusal> check(T value);

    public abstract T clamp(T value);

    public abstract JsonElement toJson(T value);

    public abstract Optional<T> fromJson(JsonElement element);

    void addFormerKey(String formerKey) {
        if (!FORMER_KEY.matcher(formerKey).matches()) {
            throw new IllegalArgumentException("former key " + formerKey + " must start with a letter, then only letters, digits, underscores, dashes or dots");
        }
        if (formerKey.equals(key)) {
            throw new IllegalArgumentException(key + " cannot be renamed from itself");
        }
        formerKeys.add(formerKey);
    }

    private static <T> Slot<T> requireMatching(String key, T defaultValue, Slot<T> slot) {
        Objects.requireNonNull(slot, () -> key + ": slot cannot be null");
        Class<?> expected = kindOf(defaultValue);
        Class<?> held = kindOf(slot.local());
        if (!expected.equals(held)) {
            throw new IllegalArgumentException(key + ": slot holds a " + held.getSimpleName() + " but the default is a " + expected.getSimpleName());
        }
        return slot;
    }

    private static Class<?> kindOf(Object value) {
        if (value instanceof List<?>) {
            return List.class;
        }
        if (value instanceof Map<?, ?>) {
            return Map.class;
        }
        if (value instanceof Enum<?> constant) {
            return constant.getDeclaringClass();
        }
        return value.getClass();
    }

    private static void requireCamelCase(String key) {
        if (!KEY.matcher(key).matches()) {
            throw new IllegalArgumentException("option key " + key + " must be camelCase, like sleepDistance");
        }
    }

    public record Range(String min, String max) {
    }

    public record Parsed<T>(T value, Refusal refusal) {
        public static <T> Parsed<T> accepted(T value) {
            return new Parsed<>(value, null);
        }

        public static <T> Parsed<T> refused(Refusal refusal) {
            return new Parsed<>(null, Objects.requireNonNull(refusal, "refusal cannot be null"));
        }

        public boolean isAccepted() {
            return refusal == null;
        }
    }
}
