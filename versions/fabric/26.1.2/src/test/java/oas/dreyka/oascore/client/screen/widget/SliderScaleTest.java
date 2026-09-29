package oas.dreyka.oascore.client.screen.widget;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class SliderScaleTest {
    private static final SliderScale DISTANCE = new SliderScale(8, 256, true);
    private static final SliderScale CHANCE = new SliderScale(0, 1, false);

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
        assertEquals(0.0, new SliderScale(5, 5, true).fraction("5"));
    }
}
