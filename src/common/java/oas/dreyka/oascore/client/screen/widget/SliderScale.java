package oas.dreyka.oascore.client.screen.widget;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.stream.Stream;
import oas.dreyka.oascore.config.Numbers;
import oas.dreyka.oascore.config.sync.payload.schema.OptionSchema;

/** Turns a slider position into a value, and back. */
public record SliderScale(double min, double max, int decimals) {
    public static final double MAX_SLIDER_SPAN = 1000;
    private static final int LEAST_DECIMALS = 2;

    public static SliderScale of(OptionSchema option) {
        return new SliderScale(Double.parseDouble(option.min()), Double.parseDouble(option.max()), decimalsOf(option));
    }

    public static boolean fits(OptionSchema option) {
        if (!option.bounded()) {
            return false;
        }
        double min = Double.parseDouble(option.min());
        double max = Double.parseDouble(option.max());
        boolean whole = option.kind() == OptionSchema.Kind.INTEGER;
        double lowest = whole ? Integer.MIN_VALUE : -Double.MAX_VALUE;
        double highest = whole ? Integer.MAX_VALUE : Double.MAX_VALUE;
        return Double.isFinite(min) && Double.isFinite(max) && min > lowest && max < highest
            && max - min <= MAX_SLIDER_SPAN;
    }

    public double fraction(String text) {
        if (max <= min) {
            return 0;
        }
        return Numbers.clamp((Double.parseDouble(text) - min) / (max - min), 0.0, 1.0);
    }

    public String text(double fraction) {
        double value = min + (max - min) * Numbers.clamp(fraction, 0.0, 1.0);
        if (decimals == 0) {
            return Long.toString(Math.round(value));
        }
        return BigDecimal.valueOf(value).setScale(decimals, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }

    private static int decimalsOf(OptionSchema option) {
        if (option.kind() == OptionSchema.Kind.INTEGER) {
            return 0;
        }
        return Stream.of(option.min(), option.max(), option.defaultText(), option.currentText())
            .mapToInt(text -> new BigDecimal(text).scale())
            .reduce(LEAST_DECIMALS, Math::max);
    }
}
