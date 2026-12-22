package oas.dreyka.oascore.gametest.screen;

import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.gui.components.AbstractWidget;
import oas.dreyka.oascore.client.screen.ConfigScreen;
import oas.dreyka.oascore.client.screen.OptionList;
import oas.dreyka.oascore.client.screen.column.ModColumn;
import oas.dreyka.oascore.client.screen.row.OptionRow;

/** Checks that no part of the settings screen overlaps another. */
public final class LayoutChecks {
    private LayoutChecks() {
    }

    public static List<String> shownKeys(ConfigScreen screen, String modId) {
        return ScreenSteps.list(screen).rows().stream()
            .filter(OptionRow.class::isInstance)
            .map(OptionRow.class::cast)
            .filter(row -> row.modId().equals(modId))
            .map(OptionRow::key)
            .toList();
    }

    public static void checkNothingOverlaps(ClientGameTestContext context, ConfigScreen screen) {
        int checked = context.computeOnClient(client -> {
            OptionList list = ScreenSteps.list(screen);
            screen.children().stream().filter(ModColumn.class::isInstance).map(ModColumn.class::cast).forEach(column ->
                ScreenSteps.check(column.getRight() <= list.getX(), "the mod column to end before the list"));
            List<OptionRow> rows = list.rows().stream()
                .filter(OptionRow.class::isInstance)
                .map(OptionRow.class::cast)
                .filter(row -> row.y() >= list.getY() && row.y() + row.height() <= list.getBottom())
                .toList();
            rows.forEach(LayoutChecks::checkControls);
            return rows.size();
        });
        ScreenSteps.check(checked > 0, "at least one setting row inside the list");
    }

    private static void checkControls(OptionRow row) {
        List<AbstractWidget> controls = row.widgets().stream().map(AbstractWidget.class::cast).toList();
        for (int index = 0; index < controls.size(); index++) {
            AbstractWidget control = controls.get(index);
            String where = row.key() + " control " + index + " at " + control.getX() + "," + control.getY();
            ScreenSteps.check(control.getX() >= row.left() && control.getRight() <= row.right()
                && control.getY() >= row.y() && control.getBottom() <= row.y() + row.height(),
                "the " + where + " inside its row");
            controls.subList(0, index).forEach(other -> ScreenSteps.check(!overlap(control, other),
                "the " + where + " clear of the control at " + other.getX() + "," + other.getY()));
        }
    }

    private static boolean overlap(AbstractWidget first, AbstractWidget second) {
        return first.getX() < second.getRight() && second.getX() < first.getRight()
            && first.getY() < second.getBottom() && second.getY() < first.getBottom();
    }
}
