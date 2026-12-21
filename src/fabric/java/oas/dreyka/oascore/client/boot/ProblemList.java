package oas.dreyka.oascore.client.boot;

import java.util.List;
import oas.dreyka.oascore.client.view.scroll.ScrollList;

/** What is wrong with the install, one row per mod to change. */
public final class ProblemList extends ScrollList<ProblemRow> {
    private final int rowWidth;

    public ProblemList(int rowWidth, List<ProblemRow> rows) {
        super(false, ProblemRow.MIN_HEIGHT);
        this.rowWidth = rowWidth;
        show(rows);
    }

    @Override
    protected int rowWidth() {
        return rowWidth;
    }
}
