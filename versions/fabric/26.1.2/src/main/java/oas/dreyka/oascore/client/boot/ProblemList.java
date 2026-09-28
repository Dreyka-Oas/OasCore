package oas.dreyka.oascore.client.boot;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;

public final class ProblemList extends ContainerObjectSelectionList<ProblemRow> {
    private final int rowWidth;

    public ProblemList(Minecraft minecraft, int width, int height, int y, int rowWidth, List<ProblemRow> rows) {
        super(minecraft, width, height, y, ProblemRow.MIN_HEIGHT);
        this.rowWidth = rowWidth;
        rows.forEach(row -> addEntry(row, row.rowHeight()));
    }

    @Override
    public int getRowWidth() {
        return rowWidth;
    }
}
