package oas.dreyka.oascore.client.screen.widget;

import java.math.BigDecimal;
import java.math.RoundingMode;
import oas.dreyka.oascore.config.sync.payload.OptionSchema;

public record SliderScale(double min, double max, boolean whole) {
    public static SliderScale of(OptionSchema option) {
        return new SliderScale(Double.parseDouble(option.min()), Double.parseDouble(option.max()),
            option.kind() == OptionSchema.Kind.INTEGER);
    }

    public double fraction(String text) {
        if (max <= min) {
            return 0;
        }
        return Math.clamp((Double.parseDouble(text) - min) / (max - min), 0.0, 1.0);
    }

    public String text(double fraction) {
        double value = min + (max - min) * Math.clamp(fraction, 0.0, 1.0);
        if (whole) {
            return Long.toString(Math.round(value));
        }
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }
}
