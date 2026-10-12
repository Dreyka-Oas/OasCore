package oas.dreyka.oascore.api.option.list;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import com.google.gson.internal.LazilyParsedNumber;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;
import oas.dreyka.oascore.api.option.Option;
import oas.dreyka.oascore.api.option.Option.Parsed;
import oas.dreyka.oascore.api.option.Refusal;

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
            boolean tooLong = entry.length() > maxLength;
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
            boolean tooLong = entry.length() > maxLength;
            return tooLong ? Optional.of(Refusal.of(Refusal.Reason.TOO_LONG, String.valueOf(maxLength))) : Optional.empty();
        }

        @Override
        public JsonElement write(String entry) {
            return new JsonPrimitive(entry);
        }
    }

    record Integers(int min, int max) implements ListEntries<Integer> {
        private static final int MOST_INT_DIGITS = 10;

        @Override
        public Parsed<Integer> read(JsonElement element) {
            if (!isNumber(element)) {
                return Parsed.refused(Refusal.of(Refusal.Reason.NOT_A_LIST));
            }
            BigDecimal number;
            try {
                number = element.getAsBigDecimal().stripTrailingZeros();
            } catch (NumberFormatException e) {
                return Parsed.refused(Refusal.of(Refusal.Reason.NOT_WHOLE_NUMBER));
            }
            if (number.scale() > 0) {
                return Parsed.refused(Refusal.of(Refusal.Reason.NOT_WHOLE_NUMBER));
            }
            boolean farTooLong = number.precision() - number.scale() > MOST_INT_DIGITS;
            return farTooLong ? Parsed.refused(outOfBounds()) : withinInt(number.toBigIntegerExact());
        }

        @Override
        public Parsed<Integer> readTyped(String text) {
            try {
                return withinInt(new BigInteger(text.strip()));
            } catch (NumberFormatException e) {
                return Parsed.refused(Refusal.of(Refusal.Reason.NOT_WHOLE_NUMBER));
            }
        }

        private Parsed<Integer> withinInt(BigInteger number) {
            return number.bitLength() >= Integer.SIZE ? Parsed.refused(outOfBounds()) : Parsed.accepted(number.intValue());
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
            try {
                return finite(Double.parseDouble(text.replace(',', '.')));
            } catch (NumberFormatException e) {
                return Parsed.refused(Refusal.of(Refusal.Reason.NOT_A_NUMBER));
            }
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
            return new JsonPrimitive(new LazilyParsedNumber(plain(entry)));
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
