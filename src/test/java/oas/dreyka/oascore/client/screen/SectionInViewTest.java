package oas.dreyka.oascore.client.screen;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

/** Checks which heading the left column marks while the list scrolls. */
class SectionInViewTest {
    private static final List<Integer> TOPS = List.of(-200, 60, 250, 330);

    @Test
    void midwayTheLastHeadingAboveTheUpperThirdWins() {
        assertEquals(1, OptionList.sectionInView(TOPS, 48, 300, false));
    }

    @Test
    void atTheEndTheLastVisibleHeadingWins() {
        assertEquals(3, OptionList.sectionInView(TOPS, 48, 300, true));
    }

    @Test
    void noHeadingAboveTheThirdLineMeansNoSection() {
        assertEquals(-1, OptionList.sectionInView(List.of(200), 48, 300, false));
    }

    @Test
    void aListThatFitsWithoutScrollingMarksTheHeadingAtTheTop() {
        assertEquals(0, OptionList.sectionInView(List.of(60, 200, 300), 48, 300, false));
    }
}
