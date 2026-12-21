package oas.dreyka.oascore.client.screen.row;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.stream.IntStream;
import net.minecraft.client.gui.components.AbstractWidget;
import oas.dreyka.oascore.client.screen.EnglishScreen;
import oas.dreyka.oascore.client.screen.OptionList;
import oas.dreyka.oascore.client.screen.model.ScreenModel;
import oas.dreyka.oascore.client.screen.row.control.ToggleRow;
import oas.dreyka.oascore.config.sync.payload.schema.OptionSchema;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** The controls of a row follow it when the list scrolls, drawn or not. */
class RowPlaceTest {
    private static final int LIST_HEIGHT = 100;

    @BeforeAll
    static void bootstrap() {
        EnglishScreen.load();
    }

    @Test
    void aRowScrolledOutOfSightLeavesNoControlInTheWayOfAClick() {
        TestHost host = new TestHost(ScreenModel.awaitingServer(List.of(),
            (modId, key, text, done) -> { }, (modId, key, text, done) -> { }));
        List<ToggleRow> rows = IntStream.range(0, 20).mapToObj(index -> new ToggleRow(host, "demo", option(index))).toList();
        OptionList list = new OptionList(host);
        list.place(0, 0, 400, LIST_HEIGHT);
        list.show(rows);

        list.scrollTo(0);
        assertControlsInTheirRow(rows);
        list.scrollTo(200);
        assertControlsInTheirRow(rows);
        list.place(50, 30, 300, LIST_HEIGHT);
        assertControlsInTheirRow(rows);
        for (ToggleRow row : rows) {
            assertEquals(List.of(row.widgets().get(0)), list.children().stream()
                .filter(widget -> widget.getY() <= row.middle() && row.middle() < widget.getY() + widget.getHeight())
                .filter(widget -> widget.getWidth() > widget.getHeight()).toList());
        }
    }

    private static void assertControlsInTheirRow(List<ToggleRow> rows) {
        for (ToggleRow row : rows) {
            for (AbstractWidget widget : row.widgets()) {
                assertTrue(widget.getY() >= row.y() && widget.getY() + widget.getHeight() <= row.y() + row.height(),
                    () -> row.key() + " is at " + row.y() + ", its control at " + widget.getY());
                assertTrue(widget.getX() >= row.x() && widget.getX() + widget.getWidth() <= row.x() + row.width());
            }
        }
    }

    private static OptionSchema option(int index) {
        return new OptionSchema("switch" + index, "general", "General", false, OptionSchema.Kind.BOOL,
            "Switch " + index, "", "true", "true", "", "", 0, List.of(), List.of());
    }
}
