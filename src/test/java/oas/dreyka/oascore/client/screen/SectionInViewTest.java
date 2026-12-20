package oas.dreyka.oascore.client.screen;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class SectionInViewTest {
    private static final List<Integer> TOPS = List.of(-200, 60, 250, 330);

    @Test
    void midwayTheLastHeadingAboveTheUpperThirdWins() {
        assertEquals(1, OptionList.sectionInView(TOPS, 48, 300, 100, 500));
    }

    @Test
    void atTheEndTheLastVisibleHeadingWins() {
        assertEquals(3, OptionList.sectionInView(TOPS, 48, 300, 500, 500));
    }

    @Test
    void noHeadingAboveTheThirdLineMeansNoSection() {
        assertEquals(-1, OptionList.sectionInView(List.of(200), 48, 300, 0, 500));
    }

    @Test
    void aListThatFitsWithoutScrollingMarksTheHeadingAtTheTop() {
        assertEquals(0, OptionList.sectionInView(List.of(60, 200, 300), 48, 300, 0, 0));
    }
}
