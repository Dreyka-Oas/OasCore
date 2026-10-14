package oas.dreyka.oascore.api.option.list;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Locale;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.regex.Pattern;
import oas.dreyka.oascore.api.option.Option;
import oas.dreyka.oascore.api.option.Option.Parsed;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.config.InputForms;

public sealed interface ListEntries<E> {
    Parsed<E> read(JsonElement element);

    Parsed<E> readTyped(String text);

    Optional<Refusal> check(E entry);

    JsonElement write(E entry);

    default String normalise(String text) {
        return text.strip();
    }

    default Option.Range range() {
        return new Option.Range("", "");
    }

    default String text(E entry) {
        return write(entry).getAsString();
    }

    private static boolean isText(JsonElement element) {
        return element.isJsonPrimitive() && element.getAsJsonPrimitive().isString();
    }

    private static boolean isNumber(JsonElement element) {
        return element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber();
    }

    private static Parsed<String> readText(ListEntries<String> entries, JsonElement element) {
        return isText(element) ? Parsed.accepted(entries.normalise(element.getAsString())) : Parsed.refused(Refusal.of(Refusal.Reason.NOT_A_LIST));
    }

    record Texts(int maxLength) implements ListEntries<String> {
        @Override
        public Parsed<String> read(JsonElement element) {
            return readText(this, element);
        }

        @Override
        public Parsed<String> readTyped(String text) {
            return Parsed.accepted(text);
        }

        @Override
        public Optional<Refusal> check(String entry) {
            boolean tooLong = InputForms.length(entry) > maxLength;
            return tooLong ? Optional.of(Refusal.of(Refusal.Reason.TOO_LONG, String.valueOf(maxLength))) : Optional.empty();
        }

        @Override
        public JsonElement write(String entry) {
            return new JsonPrimitive(entry);
        }
    }

    record Ids(int maxLength) implements ListEntries<String> {
        private static final Pattern ID = Pattern.compile("[a-z0-9_.-]+:[a-z0-9_./-]+");
        private static final String DEFAULT_NAMESPACE = "minecraft:";

        @Override
        public String normalise(String text) {
            String id = text.strip().toLowerCase(Locale.ROOT);
            return id.contains(":") ? id : DEFAULT_NAMESPACE + id;
        }

        @Override
        public Parsed<String> read(JsonElement element) {
            return readText(this, element);
        }

        @Override
        public Parsed<String> readTyped(String text) {
            return Parsed.accepted(text);
        }

        @Override
        public Optional<Refusal> check(String entry) {
            if (!ID.matcher(entry).matches()) {
                return Optional.of(Refusal.of(Refusal.Reason.BAD_ID));
            }
            boolean tooLong = InputForms.length(entry) > maxLength;
            return tooLong ? Optional.of(Refusal.of(Refusal.Reason.TOO_LONG, String.valueOf(maxLength))) : Optional.empty();
        }

        @Override
        public JsonElement write(String entry) {
            return new JsonPrimitive(entry);
        }
    }

    record Integers(int min, int max) implements ListEntries<Integer> {
        @Override
        public Parsed<Integer> read(JsonElement element) {
            return isNumber(element) ? readTyped(element.getAsString()) : Parsed.refused(Refusal.of(Refusal.Reason.NOT_A_LIST));
        }

        @Override
        public Parsed<Integer> readTyped(String text) {
            Optional<BigInteger> number = InputForms.wholeNumber(text);
            if (number.isEmpty()) {
                return Parsed.refused(Refusal.of(Refusal.Reason.NOT_WHOLE_NUMBER));
            }
            return number.get().bitLength() >= Integer.SIZE ? Parsed.refused(outOfBounds()) : Parsed.accepted(number.get().intValue());
        }

        private Refusal outOfBounds() {
            return Refusal.of(Refusal.Reason.OUT_OF_BOUNDS, String.valueOf(min), String.valueOf(max));
        }

        @Override
        public Optional<Refusal> check(Integer entry) {
            boolean outside = entry < min || entry > max;
            return outside ? Optional.of(outOfBounds()) : Optional.empty();
        }

        @Override
        public JsonElement write(Integer entry) {
            return new JsonPrimitive(entry);
        }

        @Override
        public Option.Range range() {
            return new Option.Range(String.valueOf(min), String.valueOf(max));
        }
    }

    record Decimals(double min, double max) implements ListEntries<Double> {
        @Override
        public Parsed<Double> read(JsonElement element) {
            return isNumber(element) ? finite(element.getAsDouble()) : Parsed.refused(Refusal.of(Refusal.Reason.NOT_A_LIST));
        }

        @Override
        public Parsed<Double> readTyped(String text) {
            OptionalDouble number = InputForms.plainDecimal(text);
            return number.isPresent() ? Parsed.accepted(number.getAsDouble()) : Parsed.refused(Refusal.of(Refusal.Reason.NOT_A_NUMBER));
        }

        private static Parsed<Double> finite(double number) {
            return Double.isFinite(number) ? Parsed.accepted(number) : Parsed.refused(Refusal.of(Refusal.Reason.NOT_A_NUMBER));
        }

        @Override
        public Optional<Refusal> check(Double entry) {
            boolean outside = entry < min || entry > max;
            return outside ? Optional.of(Refusal.of(Refusal.Reason.OUT_OF_BOUNDS, plain(min), plain(max))) : Optional.empty();
        }

        @Override
        public JsonElement write(Double entry) {
            return new JsonPrimitive(new BigDecimal(plain(entry)));
        }

        @Override
        public String text(Double entry) {
            return plain(entry);
        }

        @Override
        public Option.Range range() {
            return new Option.Range(plain(min), plain(max));
        }

        private static String plain(double number) {
            return BigDecimal.valueOf(number).stripTrailingZeros().toPlainString();
        }
    }
}
