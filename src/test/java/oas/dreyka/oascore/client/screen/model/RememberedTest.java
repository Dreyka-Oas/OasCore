package oas.dreyka.oascore.client.screen.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Checks when a remembered value is built again. */
class RememberedTest {
    private final List<Integer> built = new ArrayList<>();
    private final Remembered<Integer, StringBuilder> cut = new Remembered<>(width -> {
        built.add(width);
        return new StringBuilder("cut to " + width);
    });

    @Test
    void theTextIsReusedWhileItsInputsStayTheSame() {
        StringBuilder first = cut.get(240);

        assertSame(first, cut.get(240));
        assertSame(first, cut.get(Integer.valueOf(240)));
        assertEquals(List.of(240), built);
    }

    @Test
    void theTextIsRebuiltWhenAnInputChanges() {
        cut.get(240);
        cut.get(180);
        cut.get(180);
        cut.get(240);

        assertEquals(List.of(240, 180, 240), built);
    }
}
