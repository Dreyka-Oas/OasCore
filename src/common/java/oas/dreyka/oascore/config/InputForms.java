package oas.dreyka.oascore.config;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import oas.dreyka.oascore.api.option.Option.Parsed;
import oas.dreyka.oascore.api.option.Refusal;

/** The forms of numbers and texts accepted, the same when typed and in a file. */
public final class InputForms {
    private static final Pattern PLAIN_DECIMAL = Pattern.compile("[+-]?(?:[0-9]+\\.?[0-9]*|\\.[0-9]+)(?:[eE][+-]?[0-9]+)?");

    private InputForms() {
    }

    public static OptionalDouble plainDecimal(String text) {
        String plain = text.strip().replace(',', '.');
        double number = PLAIN_DECIMAL.matcher(plain).matches() ? Double.parseDouble(plain) : Double.NaN;
        return Double.isFinite(number) ? OptionalDouble.of(number) : OptionalDouble.empty();
    }

    public static Optional<BigInteger> wholeNumber(String text) {
        try {
            return Optional.of(new BigInteger(text.strip()));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    public static int length(String text) {
        return text.codePointCount(0, text.length());
    }

    public static Parsed<Integer> parseInt(String text, Supplier<Refusal> outOfBounds) {
        Optional<BigInteger> number = wholeNumber(text);
        if (number.isEmpty()) {
            return Parsed.refused(Refusal.of(Refusal.Reason.NOT_WHOLE_NUMBER));
        }
        return number.get().bitLength() >= Integer.SIZE ? Parsed.refused(outOfBounds.get()) : Parsed.accepted(number.get().intValue());
    }

    public static Parsed<Double> parseDecimal(String text) {
        OptionalDouble number = plainDecimal(text);
        return number.isPresent() ? Parsed.accepted(number.getAsDouble()) : Parsed.refused(Refusal.of(Refusal.Reason.NOT_A_NUMBER));
    }

    public static String plain(double number) {
        return BigDecimal.valueOf(number).stripTrailingZeros().toPlainString();
    }

    public static Optional<Refusal> tooLong(int length, int longest) {
        return length > longest ? Optional.of(Refusal.of(Refusal.Reason.TOO_LONG, String.valueOf(longest))) : Optional.empty();
    }
}
