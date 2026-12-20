package oas.dreyka.oascore.config;

import java.math.BigInteger;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.regex.Pattern;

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
}
