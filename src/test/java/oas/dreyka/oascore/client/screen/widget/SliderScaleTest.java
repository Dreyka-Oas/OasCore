package oas.dreyka.oascore.client.screen.widget;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import oas.dreyka.oascore.config.sync.payload.schema.OptionSchema;
import oas.dreyka.oascore.config.sync.payload.schema.OptionSchema.Kind;
import org.junit.jupiter.api.Test;

/** Checks the values a slider can reach. */
class SliderScaleTest {
    private static final SliderScale DISTANCE = new SliderScale(8, 256, 0);
    private static final SliderScale CHANCE = new SliderScale(0, 1, 2);

    @Test
    void wholeNumbersLandOnIntegers() {
        assertEquals("8", DISTANCE.text(0));
        assertEquals("132", DISTANCE.text(0.5));
        assertEquals("256", DISTANCE.text(1));
    }

    @Test
    void decimalsKeepTwoPlacesAtMost() {
        assertEquals("0.12", CHANCE.text(0.123456));
        assertEquals("0.5", CHANCE.text(0.5));
        assertEquals("1", CHANCE.text(1));
    }

    @Test
    void theHandleStaysOnTheTrack() {
        assertEquals(1.0, DISTANCE.fraction("300"));
        assertEquals(0.0, DISTANCE.fraction("0"));
        assertEquals(0.5, DISTANCE.fraction("132"));
    }

    @Test
    void aRangeOfOneValueKeepsTheHandleAtTheStart() {
        assertEquals(0.0, new SliderScale(5, 5, 0).fraction("5"));
    }

    @Test
    void aSliderOnlyForAFiniteModestRangeInsideTheType() {
        assertTrue(SliderScale.fits(number(Kind.INTEGER, "8", "256", "48")));
        assertTrue(SliderScale.fits(number(Kind.DECIMAL, "0", "1", "0.25")));
        assertFalse(SliderScale.fits(number(Kind.INTEGER, "1", Integer.toString(Integer.MAX_VALUE), "100")));
        assertFalse(SliderScale.fits(number(Kind.INTEGER, Integer.toString(Integer.MIN_VALUE), "10", "0")));
        assertFalse(SliderScale.fits(number(Kind.INTEGER, "0", "100000", "10")));
        String highest = BigDecimal.valueOf(Double.MAX_VALUE).toPlainString();
        assertFalse(SliderScale.fits(number(Kind.DECIMAL, "0", highest, "1")));
    }

    @Test
    void aDecimalKeepsThePrecisionTheOptionPrints() {
        SliderScale scale = SliderScale.of(number(Kind.DECIMAL, "0", "1", "0.125"));

        assertEquals("0.125", scale.text(0.125));
        assertEquals("0.123", scale.text(0.123456));
    }

    private static OptionSchema number(Kind kind, String min, String max, String value) {
        return new OptionSchema("amount", "general", "General", false, kind, "Amount", "", value, value, min, max, 0,
            List.of(), List.of());
    }
}
