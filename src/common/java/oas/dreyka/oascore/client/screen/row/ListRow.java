package oas.dreyka.oascore.client.screen.row;

import oas.dreyka.oascore.client.view.scroll.ScrollRow;

/** A row of the list of options: a heading or an option. */
public abstract class ListRow extends ScrollRow {
    public boolean isHeading(String modId, String category) {
        return false;
    }
}
