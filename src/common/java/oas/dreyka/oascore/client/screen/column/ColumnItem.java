package oas.dreyka.oascore.client.screen.column;

import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.view.scroll.ScrollRow;

/** A line of the left column: a mod, or a category of the mod on display. */
public abstract class ColumnItem extends ScrollRow {
    static final int HEIGHT = 20;

    protected abstract void activate();

    /** What the narrator reads. */
    protected abstract Component narration();

    protected boolean isMod(String modId) {
        return false;
    }

    @Override
    public final int height() {
        return HEIGHT;
    }
}
